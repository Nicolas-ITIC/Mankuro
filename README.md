# Mankuro

App Android de biblioteca de mangas i manhwas (Institut TIC de Barcelona).

## Documentació

| Document | Què explica |
|---|---|
| [MenuNavegacio.md](MenuNavegacio.md) | Menú de navegació inferior i com es carreguen els Fragments |
| [LlistesISplash.md](LlistesISplash.md) | Pantalla inicial (splash) i llistes dinàmiques (RecyclerView, Adapter i Holder) |
| [BibliotecaFiltres.md](BibliotecaFiltres.md) | Arquitectura MVVM a la Biblioteca: com els Filtres funcionen amb `ViewModel` i un `Adapter` dinàmic |
| [Accessibilitat.md](Accessibilitat.md) | Accions d'accessibilitat, proves i limitacions |
| [ArquitecturaMVVM.md](ArquitecturaMVVM.md) | Patró MVVM, classes `ViewModel`, `LiveData` i validacions de Login i Registre |

## Activitat 06 - Menú i llistes

| Què demana l'activitat | On està explicat |
|---|---|
| Pantalla inicial (splash) amb animació | [LlistesISplash.md](LlistesISplash.md), apartat 1 |
| Menú de navegació funcional | [MenuNavegacio.md](MenuNavegacio.md) |
| RecyclerView amb Adapter i Holder | [LlistesISplash.md](LlistesISplash.md), apartat 2 |
| Programació events amb viewmodel i Filtres | [BibliotecaFiltres.md](BibliotecaFiltres.md) |
| Accessibilitat | [Accessibilitat.md](Accessibilitat.md) |

## Activitat 7.1 - Login i Registre

| Què demana l'activitat | On està explicat |
|---|---|
| Separació de responsabilitats (patró MVVM) | [LogInISignUp.md](LogInISignUp.md), resum i apartat 1 |
| Ús de `ViewModel` i `LiveData` (observabilitat) | [LogInISignUp.md](LogInISignUp.md), apartat 1 |
| Recodificació i validació del Login (`LogInViewModel`) | [LogInISignUp.md](LogInISignUp.md), apartat 2 |
| Recodificació i validació del Registre (`SignUpViewModel`) | [LogInISignUp.md](LogInISignUp.md), apartat 3 |

## Resum

- **Splash:** el logotip apareix amb una animació i obre la pantalla principal.
- **Menú:** una `MainPageActivity` amb un `BottomNavigationView` que carrega cinc Fragments (Biblioteca, Explorar, Comunitat, Perfil i Ajustos).
- **Llistes:** tres RecyclerView (Biblioteca, Explorar i Comunitat) amb dades de prova i events d'afegir, modificar i eliminar. A la Biblioteca s'apliquen **filtres per text i categoria** a través d'un `ViewModel`.
- **Accessibilitat:** pantalla d'ajustos (mida del text, alt contrast, reduir animacions i vibració), mode clar i fosc, millores de contrast, i mides tàctils a més d'avisos sonors per a TalkBack a les cerques.
- **Arquitectura MVVM (Login i Registre):** validació de formularis (usuari, correu electrònic i contrasenya) separada de la vista mitjançant `LogInViewModel`, `SignUpViewModel` i `LiveData`.
