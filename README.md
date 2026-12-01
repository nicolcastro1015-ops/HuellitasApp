# HuellitasApp 🐾

Prototipo Android (Java + Cloud Firestore) para la Fundación Huellitas: registrar, consultar,
actualizar y eliminar mascotas en adopción, con sincronización en tiempo real.

- Colección Firestore: `mascotas`
- Package: `com.example.huellitasapp`
- minSdk 24 · Java · Gradle Kotlin DSL

| Pantalla | Operación | Firestore |
|---|---|---|
| ListarActivity (principal) | READ en tiempo real, RecyclerView + CardView + MascotaAdapter | `addSnapshotListener()` |
| AgregarActivity | CREATE con validación | `add()` |
| VerActivity | Detalle por ID + Eliminar con AlertDialog | `document(id).get()` / `delete()` |
| EditarActivity | UPDATE por ID, vuelve al listado | `document(id).update()` |

El ID del documento viaja entre pantallas con `putExtra("id_mascota", id)`.

## Guía de pruebas

1. Abrir la app → aparece "Aún no hay mascotas registradas".
2. Pulsar **+ Agregar mascota** → guardar con el nombre vacío → aviso en el campo;
   dejar "Seleccionar especie" → aviso "Seleccione la especie". (La descripción es opcional.)
3. Registrar 3 mascotas (ej. Canela/Perro/3/vacunado/Disponible) → Toast de éxito y
   las 3 aparecen solas en el listado.
4. Tocar una tarjeta → VerActivity muestra los 6 campos de esa mascota.
5. **Editar** → los datos aparecen cargados → cambiar el estado a "Adoptado" → Guardar →
   vuelve al listado con el cambio.
6. **Eliminar** → aparece el diálogo → *Cancelar* no borra nada → *Sí, eliminar* la borra y vuelve al listado.
7. Tiempo real: los cambios se reflejan automáticamente en el listado sin recargar.
