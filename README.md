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

## 1. Configurar Firebase (obligatorio antes de ejecutar)

1. Entra a https://console.firebase.google.com → **Agregar proyecto** → nombre `HuellitasApp`.
2. Pulsa el ícono de **Android** y en *Nombre del paquete* escribe exactamente:
   `com.example.huellitasapp`
3. Descarga **google-services.json** y cópialo en la carpeta `app/`
   (vista *Project* en Android Studio, al lado de `app/build.gradle.kts`).
4. **Compilación → Firestore Database → Crear base de datos →** modo de prueba.
5. Si aparece `PERMISSION_DENIED`, en la pestaña **Reglas** usa (solo para el laboratorio):

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

6. En Android Studio: **Sync Now** y ejecuta en el emulador (con Internet).

La colección `mascotas` se crea sola al registrar la primera mascota.

## 2. Guía de pruebas

1. Abrir la app → aparece "Aún no hay mascotas registradas".
2. Pulsar **+ Agregar mascota** → guardar con el nombre vacío → aviso en el campo;
   dejar "Seleccionar especie" → aviso "Seleccione la especie". (La descripción es opcional.)
3. Registrar 3 mascotas (ej. Canela/Perro/3/vacunado/Disponible) → Toast de éxito y
   las 3 aparecen solas en el listado.
4. En Firebase Console → Firestore → `mascotas`: verificar que `edad` es *number*
   y `vacunado` es *boolean*, y que no existe un campo `id`.
5. Tocar una tarjeta → VerActivity muestra los 6 campos de esa mascota.
6. **Editar** → los datos aparecen cargados → cambiar el estado a "Adoptado" → Guardar →
   vuelve al listado con el cambio.
7. **Eliminar** → aparece el diálogo → *Cancelar* no borra nada → *Sí, eliminar* la borra y vuelve al listado.
8. Tiempo real: con la app abierta, editar un documento desde Firebase Console → la lista cambia sola.

## 3. Commits sugeridos

```
git commit -m "Configuracion de Firebase, Gradle y clase Mascota"
git commit -m "ListarActivity con RecyclerView, CardView y tiempo real"
git commit -m "AgregarActivity: registro con add() y validaciones"
git commit -m "VerActivity: detalle por ID recibido via Intent"
git commit -m "EditarActivity: actualizacion con update()"
git commit -m "Eliminar con AlertDialog y delete() por ID"
```
