# LockerFlow - Patron State

Este proyecto es una plataforma interactiva de última milla (gestión de casilleros inteligentes) desarrollada enteramente en **Java Puro (sin frameworks externos como Spring Boot)** y apoyada por una interfaz Web dinámica a través del servidor HTTP nativo de Java.

## Caso de Uso
El flujo natural involucra dos tipos de usuarios:
1. **Mensajeros (Couriers):** Pueden reservar casilleros vacíos y depositar paquetes. Al depositar, el sistema genera de manera segura un **Token Secreto**.
2. **Clientes (Recipients):** Conocen su Token Secreto (simulando envío por SMS) y lo utilizan en el respectivo casillero para validar la entrega y completar el retiro, dejando de nuevo el casillero vacío.

## ¿Dónde se aplica el Patrón State?
El caso principal para el **Patrón State** se evidencia en el manejo de los estados físicos del casillero.
En lugar de depender de sentencias `if / else if` anidadas que vuelven al código propenso a errores, nuestra clase base de Dominio (`Locker.java`, el _Context_) delega la lógica de negocio a la interfaz de estado (`LockerStatus.java`, el _State_). 

Tenemos estados independientes (Clases Concretas) con responsabilidades únicas:
- **`Empty`** (Vacío): Solo permite pasar a Reservado (`Booked`).
- **`Booked`** (Reservado): Solo permite Depositar (`deposit()`), y pasa el casillero a Ocupado.
- **`Loaded`** (Ocupado): Aloja el paquete y su Token de seguridad. Solo permite Retirar (`withdraw()`), regresando a estado `Empty`.

Si un usuario intenta "Depositar" un paquete en un casillero que ya está "Ocupado" (`Loaded`), esta clase de estado aborta el circuito automáticamente sin afectar el resto de la aplicación, garantizando el principio de *Clean Architecture*.

## Estructura de Carpetas

La arquitectura obedece al diseño de Capas Limpias (Clean Architecture):

- `src/com/lockerflow/domain`: **Capa Core**. Contiene el modelo de dominio (`Locker`, `User`, `Parcel`) y los comportamientos puros del Patrón State (`LockerStatus` y sus variaciones).
- `src/com/lockerflow/application`: **Capa de Casos de Uso**. Contiene `LockerRegistry`, servicio responsable de validar permisos antes de interactuar con el dominio.
- `src/com/lockerflow/infrastructure`: **Capa de Persistencia**. Implementación de almacenamiento en memoria (`Repositories`).
- `src/com/lockerflow/presentation`: **Capa de API**. Levanta `WebServer.java` utilizando la API de red nativa (`com.sun.net.httpserver`) de Java para montar nuestras rutas web.
- `src/public`: **Capa Visual Web**. `index.html` con Vanila JS y CSS puro para la visualización del Dashboard.
- `src/Main.java`: Punto de entrada único (Entry Point).
