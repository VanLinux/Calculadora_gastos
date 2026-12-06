# Calculadora de gastos

Aplicación Android minimalista para controlar gastos e ingresos con un presupuesto por periodo. Versión preliminar 0.2.1.

## Uso
1. En Ajustes, define el presupuesto en MXN y las fechas de inicio y fin (inclusivas).
2. Introduce el importe con el teclado propio. Añade un concepto solo si lo deseas.
3. Pulsa Registrar gasto. Para ingresos, cambia el tipo antes de registrar.
4. Toca el saldo oculto para consultarlo. En Historial puedes revisar, editar, eliminar y exportar movimientos en CSV.
5. Al vencer un periodo, crea el siguiente; los anteriores se conservan.

Incluye temas Minimal oscuro, Minimal claro, Gruvbox y AMOLED; alerta al alcanzar el límite y aviso opcional al 80 %. Los datos se almacenan en SQLite local, sin cuentas ni permisos de Internet.

## Descarga
Consulta [Releases](https://github.com/VanLinux/Calculadora_gastos/releases) para las versiones de prueba. Android 7.1 o superior. El APK usa firma de depuración; no es una versión de producción. Una futura firma distinta puede impedir actualizar sin desinstalar, lo cual borraría los datos locales. Exporta tu historial antes de cambiar de firma.

## Compilación
JDK 17, Android SDK 35, Gradle 8.9. Ejecuta gradle :app:assembleDebug. El APK queda en app/build/outputs/apk/debug/app-debug.apk. GitHub Actions realiza la compilación y publica una versión preliminar si tiene permisos. No se incluye Gradle Wrapper.

## Estado
Versión experimental; requiere pruebas en dispositivo y firma persistente antes de una publicación estable.

## Novedades 0.2.0

- Interfaz adaptable, paneles en paralelo en pantallas anchas, teclado con botones de al menos 48 dp, importe de tamaño automático y desplazamiento de respaldo en pantallas muy pequeñas.
- Color del importe de gasto según consumo neto proyectado (gastos anteriores menos ingresos más el gasto en edición, dividido por el presupuesto): verde <50 %, amarillo 50–<80 %, amarillo intenso 80–<90 %, rojo >=90 %, incluido el exceso. Tonalidades de contraste por tema. El saldo numérico sigue oculto por defecto.
- Compatibilidad prevista con Android 7.1 mediante desugaring de java.time, pendiente de prueba en dispositivo.
- Pruebas unitarias de los límites ejecutadas por GitHub Actions antes de ensamblar el APK.

## Corrección 0.2.1

- El visor numérico evita el desplazamiento horizontal para ajustar importes largos al ancho disponible.
