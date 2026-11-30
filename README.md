# IntervalsSyncAndroid
Proyecto Android nativo reconstruido para GitHub Actions.

## Compilación
Cada push ejecuta `.github/workflows/android.yml` y publica `app-debug.apk` como artefacto.

## Funciones
- Actividades Intervals.icu → Strava y Runalyze.
- Wellness → Runalyze: HRV, FC reposo, sueño, presión arterial, glucosa, temperatura y estado mental.
- `422 duplicate` se cuenta como omitido y queda marcado localmente.
- Diagnóstico detallado y mensajes separados por servicio.

## Autenticación
- Intervals: Basic Auth (`API_KEY` como usuario y clave personal como contraseña).
- Runalyze: cabecera `token`, sin Bearer.
- Strava: renovación con Client ID, Client Secret y Refresh Token.
