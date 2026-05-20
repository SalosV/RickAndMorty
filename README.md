# Rick and Morty Characters

Aplicación Android que consume la [Rick and Morty API](https://rickandmortyapi.com/api) y muestra una lista de personajes.

## Stack

- **Kotlin** + **Jetpack Compose** + **Material 3**
- **MVVM** con `StateFlow`
- **Hilt** para inyección de dependencias
- **Retrofit** + **kotlinx.serialization** para networking
- **Coil 3** para carga de imágenes
- **Coroutines** para concurrencia

## Arquitectura

Tres capas, intencionalmente delgadas:

```
UI (Composable)  →  ViewModel  →  Repository  →  ApiService
```

- **UI**: Composables stateless que reciben `UiState` y callbacks. El composable raíz observa el `StateFlow` con `collectAsStateWithLifecycle` y delega el render a un `Content` puro.
- **ViewModel**: expone un `StateFlow<CharactersUiState>` y una función `loadCharacters()` que se usa tanto en la carga inicial como en el retry. 
- **Repository**: clase concreta que envuelve la API.

## Decisiones técnicas

### MVVM minimal, sin capa de dominio ni use cases

Consideré agregar `domain/` con `GetCharactersUseCase`, pero un use case que solo invoca un repository sin lógica adicional es ceremonia: agrega un archivo y una indirección sin reducir acoplamiento ni habilitar test alguno que no se pueda hacer mockeando el repository directo. Los use cases aportan valor cuando hay composición de fuentes, transformaciones de negocio o reutilización entre features. Acá no aplica ninguno.

### Sin separación DTO / modelo de dominio

Una sola `data class Character` anotada con `@Serializable`. Separar DTO de modelo de dominio con un mapper se justifica cuando hay múltiples fuentes (cache + remoto), cuando la API es inestable o cuando los nombres de campo difieren. Ninguno aplica acá. Si en el futuro agrego Room para offline, ahí sí separo.

### Repository como clase concreta, sin interfaz

Con `@Inject constructor` Hilt la resuelve sin `@Binds`. MockK puede mockear clases concretas sin problemas para tests. Una interfaz se justificaría con múltiples implementaciones o con un módulo que oculta la implementación; ninguno es el caso.

### Hilt para una sola pantalla

Es una decisión que podría ser cuestionable en el proyecto. Sin embargo, lo asumo. Para una sola feature, un Factory manual del ViewModel funcionaría igual. Incluí Hilt porque (a) es lo estándar en proyectos Android de producción, (b) la prueba o proceso pide demostrar criterio técnico, lo que incluye saber usar el ecosistema. El setup para una sola pantalla es defendible si se entiende el trade-off.

## Lo que dejé afuera deliberadamente

| Feature | Por qué                                                                                                                                                    |
|---|------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Paginación / Paging 3 | No la pide el challenge. Agregar Paging cambia la estructura de los datos del VM y del Repository. El parámetro `page` quedó en la API pero no se explota. |
| Separación en módulos | Para una pantalla, multimodule es ceremonia.                                                                                                               |

## Qué mejoraría con más tiempo

En orden de prioridad:

1**Paginación con Paging 3** integrada al `LazyColumn`.
2**Pantalla de detalle** con navegación Compose, mostrando episodios, ubicación y origen.
3**Buscador y filtros** (status, especie) usando el endpoint `/character/?name=&status=`.

## Uso de IA

Usé Claude para:

- **Validar trade-offs arquitectónicos** antes de empezar (Clean Architecture full vs MVVM minimal, Hilt vs DI manual, separación de DTOs vs modelo único).
- **Sanity check de patrones específicos**: representación de errores (`ErrorType` enum vs `UiText` wrapper vs String directo), cancelación de jobs en el VM, uso correcto de `collectAsStateWithLifecycle`.
- **Revisión de errores**: Inconvenientes por incompatibilidades de versiones en algunas dependencias, que resolví con ajustes manuales.

La implementación se escribió a mano siguiendo las decisiones tomadas. Cada bloque de código está revisado y entiendo el por qué de cada línea; puedo defenderlo en entrevista. No usé IA para auto-completar sin entender ni para escribir tests.

## Cómo correr

1. Clonar el repositorio
2. Abrir en Android Studio (Iguana o superior recomendado)
3. Sync de Gradle
4. Run sobre device o emulador con API 24+
