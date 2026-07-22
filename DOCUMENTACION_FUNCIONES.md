# 📜 DOCUMENTACIÓN COMPLETA DE FUNCIONES Y CAPACIDADES - KOSHERLOCK / KOSHERLOCK MDM

---

## 📌 1. Visión General del Sistema
**Kosherlock / Kosherlock** es una plataforma integral de **Control Parental, MDM (Mobile Device Management) y Filtrado de Contenidos Kosher** diseñada para dispositivos Android. Su arquitectura se compone de:

1. **Aplicación Android Nativa (Cliente MDM)**: Instalada con privilegios de *Device Owner* (Propietario del Dispositivo) y Servicio de Accesibilidad/VPN.
2. **Panel Web de Administración (`https://kosherlock-nueva.web.app`)**: Interfaz web moderna de control remoto centralizado en tiempo real.
3. **Servicios de Nube (Firebase & Cloud Functions)**: Sincronización instantánea de políticas, base de datos en tiempo real y entrega de comandos mediante Firebase Cloud Messaging (FCM).

---

## 🔒 2. Capa de Seguridad y Restricciones del Sistema (Device Owner)
Al instalarse como *Device Owner* (Propietario del Dispositivo mediante depuración ADB), el sistema aplica restricciones nativas a nivel del Kernel de Android que no pueden ser evitadas por el usuario:

* **Bloqueo de Restablecimiento a Fábrica (`DISALLOW_FACTORY_RESET`)**: Impide que el usuario borre o formateé el teléfono desde los Ajustes de Android o desde el Menú de Recuperación (Recovery).
* **Bloqueo de Modo Seguro (`DISALLOW_SAFE_BOOT`)**: Bloquea el reinicio del celular en "Modo Seguro" para evitar saltarse los servicios de supervisión.
* **Bloqueo de Instalación de Apps Desconocidas (`DISALLOW_INSTALL_UNKNOWN_SOURCES`)**: Prohíbe la instalación de archivos APK de orígenes externos no autorizados.
* **Bloqueo de Desinstalación de Aplicaciones (`DISALLOW_UNINSTALL_APPS`)**: Imposibilita la desinstalación de Kosherlock o de aplicaciones protegidas seleccionadas por el administrador.
* **Bloqueo de Creación de Usuarios e Invitados (`DISALLOW_ADD_USER` / `DISALLOW_USER_SWITCH`)**: Elimina el menú de usuarios secundarios o perfiles de invitado en Android.
* **Bloqueo de Ajustes de Cuentas (`DISALLOW_MODIFY_ACCOUNTS`)**: Impide añadir o quitar cuentas de Google o correo del sistema sin autorización.
* **Bloqueo de Ajustes de VPN y Red (`DISALLOW_CONFIG_VPN` / `DISALLOW_CONFIG_WIFI`)**: Impide alterar o apagar la configuración de la VPN o la red Wi-Fi.
* **Desactivación de Cámara, Bluetooth y Anclaje a Red (`TETHERING`)**: Desactiva el uso físico de la cámara, la transferencia de archivos por Bluetooth o la zona Wi-Fi compartida desde el panel web.

---

## 🛡️ 3. Capa de Autoprotección y Anti-Evasión (Watchdog & Accesibilidad)

* **Servicio Guardián en Primer Plano (`WatchdogForegroundService`)**:
  - Corre continuamente en primer plano con máxima prioridad de sistema.
  - Verifica cada pocos segundos que todos los servicios críticos (VPN, Accesibilidad, Sincronización) estén encendidos y operativos.
  - Si el sistema operativo intenta cerrar un servicio por falta de memoria, el Guardián lo vuelve a iniciar inmediatamente.

* **Servicio de Accesibilidad e Intercepción de Ajustes (`KosherlockAccessibilityService`)**:
  - **Supervisión de Pantalla en Tiempo Real**: Detecta cuándo el usuario ingresa a secciones sensibles de los Ajustes del sistema (para intentar quitar permisos, desactivar accesibilidad o modificar la hora).
  - **Pantalla de Protección Anti-Evasión**: Al detectar una intrusión en Ajustes, despliega una pantalla de bloqueo infranqueable solicitando el PIN de administrador.
  - **Filtro de Pestañas Específicas en Aplicaciones**:
    - **WhatsApp (Estados y Canales)**: Bloquea específicamente el acceso a la pestaña de "Novedades/Estados" o "Canales" si el administrador lo activa, permitiendo usar el chat de texto de manera normal.
    - **Mercado Pago (Ofertas y Beneficios)**: Bloquea visualmente la sección de ofertas y descuentos dentro de la app oficial de Mercado Pago.

---

## 🌐 4. Filtro de Red y VPN DNS (Capa 3 - `KosherVpnService`)

* **Filtro DNS Local de Ultra-Baja Latencia (0ms)**:
  - Intercepta las consultas DNS a nivel de paquete UDP en el puerto 53 de la interfaz TUN.
  - Si un dominio está bloqueado, responde inmediatamente con `0.0.0.0` (0ms), haciendo que la conexión no-Kosher falle de inmediato sin consumir batería ni datos móviles.

* **Bloqueo Global de Anuncios y Trackers (`AdBlocker`)**:
  - Carga asíncrona de listas negras optimizadas (Hagezi Light) en memoria RAM (`HashSet` O(1)).
  - Bloquea la publicidad invasiva en navegadores y aplicaciones del teléfono.

* **Bloqueo de GIFs, Stickers y Tenor**:
  - Filtra dominios de servidores de GIFs (Tenor, Giphy, Gboard stickers) a nivel de red para evitar la visualización de contenido animado inapropiado.

* **Bloqueo Granular de Ofertas en Mercado Pago por VPN**:
  - Bloquea específicamente las peticiones a las APIs de promociones, créditos y banners comerciales de Mercado Pago/Mercado Libre.

* **Resolución Dinámica de Upstream DNS e IPv6 Estricto**:
  - Consulta dinámicamente el servidor DNS real de la red activa (Wi-Fi o Torres Celulares de Claro, Movistar, Personal, etc.) con respaldo en `8.8.8.8`.
  - Cumple estrictamente con el estándar **RFC 2460** inyectando Checksums UDP válidos en respuestas IPv6, garantizando total compatibilidad con Android 13+.

---

## 👁️ 5. Inteligencia Artificial y Filtro Visor en Pantalla (`AIContentGate`)

* **Supervisión de Imágenes en Pantalla con IA**:
  - Analiza recortes de pantalla mediante modelos locales optimizados de TensorFlow Lite y heurísticas avanzadas de detección de tonos de piel.
  - Oculta o difumina elementos inapropiados en tiempo real sin enviar imágenes fuera del dispositivo (100% privado y local).

* **Bloqueo de Fotos en Google Maps (`mapsImageBlockingEnabled`)**:
  - Filtro dedicado para bloquear imágenes y fotos de lugares dentro de Google Maps mientras se mantiene la navegación GPS totalmente funcional.

---

## 📱 6. Gestión de Aplicaciones y Modo Sigilo

* **Ocultar y Suspender Apps (`HIDE_APP` / `SUSPEND_APP`)**:
  - Permite al administrador ocultar el ícono de cualquier app del lanzador o congelar su ejecución en el sistema.

* **Modo Sigilo (Stealth Mode)**:
  - Opción para ocultar la propia app Kosherlock / Kosherlock del cajón de aplicaciones del teléfono para evitar distracciones o manipulación del usuario.

* **Modo Kiosco (`KioskLauncherActivity`)**:
  - Reemplaza el lanzador principal de Android por una interfaz segura que restringe el uso del celular únicamente a las apps aprobadas.

* **Tienda Interna y Auto-Actualización (`SelfUpdater`)**:
  - Descarga e instala actualizaciones de la propia aplicación o de apps autorizadas de forma silenciosa o asistida sin necesidad de contar con Google Play Store.

---

## 🖥️ 7. Panel Web de Administración Centralizado (`https://kosherlock-nueva.web.app`)

* **Monitoreo en Tiempo Real**:
  - Muestra el estado *"En línea / Desconectado"*, nivel de batería, dirección IP, versión de la app y timestamp de la última conexión de cada dispositivo.

* **Control Individual y de Grupos**:
  - Permite enviar comandos a un celular específico o aplicar políticas globales masivas a un grupo completo de dispositivos.

* **Ejecución Instantánea de Comandos (Push FCM)**:
  - Activación/Desactivación al instante de políticas como: *Bloquear Cámara, Bloquear Wi-Fi, Bloquear Restablecimiento, Bloquear VPN, Bloquear Anuncios, Bloquear Estados de WhatsApp, Bloquear Ofertas MP (Accesibilidad o VPN), etc.*

---

## 🏆 Resumen de Diferenciadores Clave
1. **No requiere Root**: Funciona en cualquier celular Android estándar con privilegios *Device Owner*.
2. **Máxima Eficiencia de Batería**: El filtro VPN opera localmente en bucle directo sin servidores intermedios de pago ni consumo excesivo de batería.
3. **Resistencia Infranqueable**: Diseñado para resistir intentos de evasión por cambio de hora, desinstalación, modo seguro o ingreso a los ajustes.
