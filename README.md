# ordonez-post1-u4 — TaskManager

**Aplicaciones Móviles · Unidad 4 · Post-Contenido 1**  
Universidad de Santander (UDES) · Ingeniería de Sistemas · 2026  
**Autor:** Ordonez Aguilar

---

## Descripción

Aplicación Android de gestión de tareas que implementa **Room Database** con Entity, DAO y Database, expone los datos mediante **ViewModel** y **StateFlow**, y aplica la **Migration API** de Room para realizar una migración de esquema de versión 1 a versión 2 sin pérdida de datos.

---

## Arquitectura

```
com.universidad.taskmanager/
├── data/
│   ├── local/
│   │   ├── TaskEntity.kt        ← Entidad Room (tabla "tasks")
│   │   ├── TaskDao.kt           ← DAO con Flow reactivo
│   │   ├── AppDatabase.kt       ← Base de datos Room v2
│   │   └── Migrations.kt        ← MIGRATION_1_2
│   └── TaskRepository.kt        ← Repositorio de datos
└── ui/
    ├── TaskViewModel.kt          ← ViewModel con StateFlow
    └── theme/                    ← Tema de la app
```

---

## Tecnologías utilizadas

| Tecnología | Versión | Uso |
|---|---|---|
| Kotlin | 2.0.21 | Lenguaje principal |
| Jetpack Compose | BOM 2024.09 | UI declarativa |
| Room | 2.7.0 | Persistencia local |
| ViewModel + StateFlow | 2.10.0 | Estado de UI reactivo |
| Coroutines | 1.8.1 | Operaciones asíncronas |
| KSP | 2.0.21-1.0.28 | Procesador de anotaciones |

---

## Esquema de la Base de Datos

### Versión 1
```sql
CREATE TABLE tasks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    isCompleted INTEGER NOT NULL DEFAULT 0,
    createdAt INTEGER NOT NULL
)
```

### Versión 2 — Migration 1→2
```sql
ALTER TABLE tasks ADD COLUMN priority INTEGER NOT NULL DEFAULT 1
-- 1=baja, 2=media, 3=alta
```

### Migration implementada
```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "ALTER TABLE tasks ADD COLUMN priority INTEGER NOT NULL DEFAULT 1"
        )
    }
}
```

---

## Checkpoints de verificación

### ✅ Checkpoint 1 — Room genera el schema v1

Room genera automáticamente `/schemas/1.json` al compilar con `exportSchema = true`.

![Checkpoint 1 - Schema v1](evidencias/captura_lista_tareas.png)

---

### ✅ Checkpoint 2 — App ejecuta y persiste tareas

La aplicación permite agregar, completar y eliminar tareas. Los datos persisten entre reinicios gracias a Room.

![Checkpoint 2 - Lista de tareas](evidencias/captura_lista_tareas.png)

---

### ✅ Checkpoint 3 — Migración v1→v2 exitosa

Room genera `/schemas/2.json`. Los datos ingresados en v1 persisten con `priority = 1` por defecto tras la migración.

![Checkpoint 3 - Schema v2](evidencias/captura_esquema_v2.png)

![Checkpoint 3 - Datos migrados](evidencias/captura_datos_migrados.png)

---

### ✅ Checkpoint 4 — Test de migración pasa

El test `migrate1To2_preservesDataAndAddsDefaultPriority` verifica que los datos originales persisten y que la columna `priority` se agrega con valor `1` por defecto.

![Checkpoint 4 - Test migration](evidencias/captura_test_migration.png)

---

## Commits principales

```
1. Implementa Room Database v1 con Entity, DAO y ViewModel
2. Agrega migracion v1 a v2 con columna priority
3. Agrega MigrationTest y evidencias
```

---

## Cómo ejecutar

1. Clona el repositorio:
   ```bash
   git clone https://github.com/GaoaCorp/ordonez-post1-u4.git
   ```
2. Abre en **Android Studio Panda** o superior
3. Ejecuta en emulador con **API 26** o superior (**Shift+F10**)
4. Para correr el test de migración:
   - Clic derecho sobre `MigrationTest.kt` → **Run 'MigrationTest'**
