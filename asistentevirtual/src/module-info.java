import java.awt.BasicStroke;
import java.util.Scanner;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import com.sun.nio.sctp.NotificationHandler;

public class Main {
    // Scanner para leer texto del usuario
    private static Scanner scannerTexto = new Scanner(System.in);
    // Scanner para leer números del usuario
    private static Scanner scannerNumero = new Scanner(System.in);

    // HashMap para almacenar usuarios registrados (usuario, contraseña)
    private static HashMap<String, String> usuariosRegistrados = new HashMap<>();

    // ArrayList para almacenar usuarios que han iniciado sesión
    private static ArrayList<String> usuariosSesionActiva = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("    BIENVENIDO A TAKOPI, TU ASISTENTE VIRTUAL   ");
        System.out.println("=================================================\n");

        // Solicitar el nombre del usuario
        System.out.print("Hola, ¿como te llamas? ");
        String nombre = scannerTexto.nextLine();
        System.out.println("Hola " + nombre + "!\n");

        // Solicitar la edad del usuario
        System.out.print("¿Cuantos años tienes? ");
        int edad = scannerNumero.nextInt();
        System.out.println("Tienes " + edad + " años\n");

        // Verificar si es mayor de edad
        if (edad <= 17) {
            System.out.println("==========================================");
            System.out.println("La asistente virtual no esta permitida para menores de edad");
            System.out.println("==========================================");
            return;
        } else {
            // Variable para controlar si la sesión ha sido iniciada
            boolean sesionIniciada = false;

            // Bucle para el menú de inicio de sesión/registro
            while (!sesionIniciada) {
                mostrarMenuAutenticacion();
                int opcion1 = scannerNumero.nextInt();

                // Procesar la opción seleccionada
                switch (opcion1) {
                    case 1:
                        // Intentar iniciar sesión
                        sesionIniciada = iniciar();
                        break;
                    case 2:
                        // Registrarse y automáticamente iniciar sesión si es exitoso
                        sesionIniciada = registrarse();
                        break;
                    case 3:
                        // Salir del programa
                        salir();
                        return;
                    default:
                        // Opción no válida
                        System.out.println("❌ Opción no válida. Intente nuevamente.\n");
                }
            }

            // Variable para el menú principal
            int opciones2;
            do {
                mostrarMenuPrincipal();
                opciones2 = scannerNumero.nextInt();

                // Procesar la opción del menú principal
                switch (opciones2) {
                    case 1:
                        // Mostrar la hora actual
                        hora();
                        break;
                    case 2:
                        // Mostrar la fecha actual
                        fecha();
                        break;
                    case 3:
                        // Mostrar lista de usuarios que iniciaron sesión exitosamente
                        usuarios();
                        break;
                    case 4:
                        // Volver al menú de autenticación
                        volverInicio();
                        return;
                    case 5:
                        // Cerrar sesión y salir del programa completamente
                        cerrarSesion();
                        return;
                    default:
                        // Opción no válida
                        System.out.println("❌ Opción no válida. Intente nuevamente.\n");
                }
            } while(opciones2 != 4 && opciones2 != 5);
        } 
    }

    // Método para mostrar el menú de autenticación
    private static void mostrarMenuAutenticacion() {
        System.out.println("==========================================");
        System.out.println("           MENU DE AUTENTICACION         ");
        System.out.println("==========================================");
        System.out.println("¿Que te gustaria hacer hoy?");
        System.out.println("1. Iniciar sesion");
        System.out.println("2. Registrarte");
        System.out.println("3. Salir");
        System.out.println("==========================================");
        System.out.print("Selecciona una opción: ");
    }

    // Método para mostrar el menú principal
    private static void mostrarMenuPrincipal() {
        System.out.println("\n==========================================");
        System.out.println("            MENU PRINCIPAL               ");
        System.out.println("==========================================");
        System.out.println("¿Que te gustaria hacer hoy?");
        System.out.println("1. ¿Que hora es?");
        System.out.println("2. ¿Que fecha es hoy?");
        System.out.println("3. Ver usuarios que iniciaron sesión");
        System.out.println("4. Volver al inicio");
        System.out.println("5. Cerrar sesión (Salir del programa)");
        System.out.println("==========================================");
        System.out.print("Selecciona una opción: ");
    }

    // Método para registrar un nuevo usuario
    private static boolean registrarse() {
        System.out.println("\n==========================================");
        System.out.println("             REGISTRO                    ");
        System.out.println("==========================================");

        // Solicitar nombre de usuario
        System.out.print("Ingrese usuario: ");
        String usuario = scannerTexto.nextLine();

        // Verificar si el usuario ya existe
        if (usuariosRegistrados.containsKey(usuario)) {
            System.out.println("❌ El usuario ya existe. Elija otro nombre de usuario.\n");
            return false;
        }

        // Solicitar contraseña
        System.out.print("Ingrese contraseña: ");
        String contraseña = scannerTexto.nextLine();
        System.out.print("Confirme su contraseña: ");
        String confirmarContraseña = scannerTexto.nextLine();

        // Verificar que las contraseñas coincidan
        if (contraseña.equals(confirmarContraseña)) {
            // Guardar usuario en el HashMap
            usuariosRegistrados.put(usuario, contraseña);
            System.out.println("✅ Usuario " + usuario + " registrado exitosamente!");

            // Automáticamente iniciar sesión después del registro exitoso
            if (!usuariosSesionActiva.contains(usuario)) {
                usuariosSesionActiva.add(usuario);
            }
            System.out.println("✅ ¡Sesión iniciada automáticamente! Bienvenido " + usuario + "!");
            System.out.println("==========================================\n");
            return true;
        } else {
            System.out.println("❌ Las contraseñas no coinciden. Registro fallido.\n");
            return false;
        }
    }

    // Método para iniciar sesión
    private static boolean iniciar() {
        System.out.println("\n==========================================");
        System.out.println("           INICIO DE SESION              ");
        System.out.println("==========================================");

        // Solicitar credenciales
        System.out.print("Usuario: ");
        String usuario = scannerTexto.nextLine();
        System.out.print("Contraseña: ");
        String contraseña = scannerTexto.nextLine();

        // Verificar si las credenciales son correctas
        if (usuariosRegistrados.containsKey(usuario) && 
            usuariosRegistrados.get(usuario).equals(contraseña)) {

            // Agregar usuario a la lista de sesiones activas si no está ya
            if (!usuariosSesionActiva.contains(usuario)) {
                usuariosSesionActiva.add(usuario);
            }

            System.out.println("✅ ¡Bienvenido " + usuario + "! Inicio de sesión exitoso.");
            System.out.println("==========================================\n");
            return true;
        } else {
            System.out.println("❌ Usuario o contraseña incorrectos. Intente nuevamente.\n");
            return false;
        }
    }

    // Método para mostrar la hora actual
    private static void hora() {
        System.out.println("\n==========================================");
        System.out.println("               HORA ACTUAL               ");
        System.out.println("==========================================");

        Date ahora = new Date();
        SimpleDateFormat formatoHora = new SimpleDateFormat("HH:mm:ss");
        System.out.println("🕒 La hora actual es: " + formatoHora.format(ahora));
        System.out.println("==========================================");
    }

    // Método para mostrar la fecha actual
    private static void fecha() {
        System.out.println("\n==========================================");
        System.out.println("              FECHA ACTUAL               ");
        System.out.println("==========================================");

        Date hoy = new Date();
        SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");
        System.out.println("📅 La fecha de hoy es: " + formatoFecha.format(hoy));
        System.out.println("==========================================");
    }

    // Método para mostrar usuarios que iniciaron sesión exitosamente
    private static void usuarios() {
        System.out.println("\n==========================================");
        System.out.println("     USUARIOS CON SESION EXITOSA        ");
        System.out.println("==========================================");

        if (usuariosSesionActiva.isEmpty()) {
            System.out.println("❌ No hay usuarios con sesión activa");
        } else {
            System.out.println("✅ Usuarios que iniciaron sesión exitosamente:");
            for (String usuario : usuariosSesionActiva) {
                System.out.println("👤 " + usuario);
            }
            System.out.println("\nTotal de usuarios con sesión activa: " + usuariosSesionActiva.size());
        }
        System.out.println("==========================================");
    }

    // Método para volver al inicio manteniendo los datos
    private static void volverInicio() {
        System.out.println("\n==========================================");
        System.out.println("         VOLVIENDO AL INICIO             ");
        System.out.println("==========================================");
        System.out.println("🔄 Los datos de usuarios registrados se mantienen guardados.");

        // Limpiar la lista de usuarios con sesión activa
        usuariosSesionActiva.clear();

        // Reiniciar el programa desde el principio
        main(new String[0]);
    }

    // Método para salir del programa completamente
    private static void salir() {
        System.out.println("\n==========================================");
        System.out.println("¡Hasta luego! Gracias por usar la asistente virtual.");
        System.out.println("==========================================");
        System.exit(0);
    }

    // Método para cerrar sesión y salir del programa
    private static void cerrarSesion() {
        System.out.println("\n==========================================");
        System.out.println("           CERRANDO SESION               ");
        System.out.println("==========================================");
        System.out.println("🔐 Cerrando sesión...");
        System.out.println("¡Hasta luego! Gracias por usar la asistente virtual.");
        System.out.println("==========================================");
        System.exit(0);
 }
}