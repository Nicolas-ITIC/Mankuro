# Lògica de Filtres i ViewModel a la Biblioteca

Aquest document detalla com s'ha implementat la funcionalitat de filtrar obres a la secció de la Biblioteca. La lògica segueix els principis de **separació de responsabilitats** (Single Responsibility Principle) a través de l'ús del `ViewModel` i un `Adapter` preparat per rebre actualitzacions dinàmiques.

---

## 1. El ViewModel i els Filtres

La lògica d'ordenar i filtrar les dades, així com mantenir l'estat de les obres afegides o eliminades, està completament delegada al `LibraryViewModel`. El fragment només "observa" els canvis.

### Llistes al ViewModel
El `ViewModel` utilitza **dues** llistes a la memòria:
1. `originalWorks`: Una llista interna que manté totes les obres de l'usuari de forma inalterada. Quan l'usuari afegeix, edita o elimina una obra, es modifica aquesta llista.
2. `_works` (LiveData): És el resultat final que veu l'usuari. Només conté les obres que compleixen amb les condicions del filtre actiu.

### Aplicació de Filtres
Quan l'usuari interactua amb el cercador de text o el menú desplegable (`Spinner`) de la interfície, el fragment crida al mètode `setFilters(query: String, type: String)` del ViewModel.

Aquest mètode guarda els criteris i executa `applyFilters()`:
```kotlin
private fun applyFilters() {
    val filteredList = originalWorks.filter { work ->
        // Criteri 1: Cerca per text
        val matchesQuery = if (currentSearchQuery.isBlank()) true else {
            work.title.contains(currentSearchQuery, ignoreCase = true)
        }
        // Criteri 2: Cerca per tipus (Manga, Manhwa...)
        val matchesType = if (currentTypeFilter == "Todos") true else {
            work.type.equals(currentTypeFilter, ignoreCase = true)
        }
        
        matchesQuery && matchesType // Ha de complir ambdós criteris
    }
    _works.value = filteredList // Actualitza la UI automàticament
}
```

Aquest enfocament permet combinar la cerca per nom i per categoria al mateix temps de forma eficient.

---

## 2. Actualització de la Interfície i l'Adapter

### LibraryFragment
El Fragment fa la funció d'un enllaç (binding) entre els inputs de l'usuari i la pantalla. 

- **Escolta inputs**: Amb `TextWatcher` sobre el buscador de text i `OnItemSelectedListener` sobre l'Spinner, captura els valors triats i els envia al ViewModel.
- **Escolta resultats**: Observa el `LiveData` (`viewModel.works.observe`). Cada cop que el `ViewModel` acaba de filtrar o de processar un canvi (afegir/eliminar), el Fragment agafa la nova llista filtrada i l'envia a l'Adapter.

### LibraryAdapter i el Holder

L'Adapter ha passat a gestionar l'estat de forma reactiva gràcies a l'arquitectura.

```kotlin
class LibraryAdapter(
    private var items: List<Work> = emptyList(),
    private val onItemClick: (Work, Int) -> Unit,
    private val onItemLongClick: (Work, Int) -> Unit
) : RecyclerView.Adapter<LibraryAdapter.WorkViewHolder>() {

    // HOLDER: enllaça els elements de l'XML
    class WorkViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        // ...
    }
    
    // ... funcions onCreateViewHolder, getItemCount i onBindViewHolder

    // 4) Actualitza la llista per complet
    fun submitList(newItems: List<Work>) {
        this.items = newItems
        notifyDataSetChanged() // Refresca les cel·les visibles
    }
}
```

L'Adapter ja no elimina ni modifica llistes directament per si mateix. En lloc de canviar les dades des de la vista, fem servir el mètode `submitList()` per dir-li "Aquí tens la nova llista de dades que ha sortit del ViewModel, mostra-la". Això evita errors de sincronització entre la vista i les dades.

---

## 3. Gestió d'Esdeveniments

Atès que l'arquitectura centralitza els canvis al `ViewModel`, totes les accions de creació i edició retornen allà:

| Acció | Com es fa | Resultat |
|---|---|---|
| **Afegir/Modificar** | L'usuari prem "+" o clica un ítem, s'obre la `EditWorkActivity`. Es retorna el resultat mitjançant l'Activity Result API. | Es crida `viewModel.addWork()` o `viewModel.updateWork()`. S'aplica a la llista base i es filtren les dades. |
| **Eliminar** | Pulsació llarga activa un `MaterialAlertDialogBuilder` per demanar confirmació a l'usuari. | S'accepta el diàleg i s'executa `viewModel.deleteWork()`. S'esborra i s'apliquen els filtres. |

---

## 4. Consideracions d'Accessibilitat

Durant el desenvolupament d'aquesta característica s'han integrat elements pensats en l'accessibilitat:
- **Descripcions de Contingut (`contentDescription`)**: L'EditText i l'Spinner disposen d'aquest atribut, detallant als lectors de pantalla la funcionalitat ("Filtro por tipo de obra").
- **Mides Tàctils Adequades**: Els controls de filtre s'han dissenyat amb un `minHeight="48dp"`, assegurant-se d'acomplir els requisits recomanats de botons accessibles.
- **Anuncis per a TalkBack**: Es fa ús del mètode natiu `announceForAccessibility` cada vegada que s'aplica una nova configuració als filtres o es clica el botó, indicant directament a l'usuari, per so, l'opció de filtre triada i quantes obres han quedat visibles en pantalla. Aquestes funcions es poden trobar al document d'`Accessibilitat.md`.
