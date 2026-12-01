
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Random;

public class Servidor {

    private static int recordIntentos = Integer.MAX_VALUE;
    private static String recordNombre = "";

    public static void main(String[] args) {

        try {
            ServerSocket servidor = new ServerSocket(5000);

            System.out.println("Servidor iniciado...");

            while (true) {

                Socket cliente = servidor.accept();

                System.out.println("Cliente conectado.");

                Thread hilo = new Thread(new Jugador(cliente));
                hilo.start();
            }

        } catch (Exception e) {

            System.out.println("Error en el servidor: " + e.getMessage());

        }
    }


    public static synchronized void actualizarRecord(int intentos, String nombre) {

        if (intentos < recordIntentos) {

            recordIntentos = intentos;
            recordNombre = nombre;
        }
    }


    public static synchronized String consultarRecord() {

        if (recordIntentos == Integer.MAX_VALUE) {

            return "OK Todavía no hay récord";

        }

        return "OK Récord: " + recordIntentos + " intentos (" + recordNombre + ")";
    }
}



class Jugador implements Runnable {

    private Socket cliente;
    private String nombre;
    private int numero;
    private int intentos;

    public Jugador(Socket cliente) {

        this.cliente = cliente;

        Random random = new Random();

        numero = random.nextInt(100) + 1;
        intentos = 0;
    }

    @Override
    public void run() {

        try {

            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(cliente.getInputStream())
            );

            PrintWriter salida = new PrintWriter(
                    cliente.getOutputStream(), true
            );

            String mensaje;
            boolean identificado = false;

            while ((mensaje = entrada.readLine()) != null) {

                mensaje = mensaje.trim();


                if (!identificado) {

                    if (mensaje.startsWith("HOLA ")) {

                        nombre = mensaje.substring(5).trim();

                        if (!nombre.isEmpty()) {

                            identificado = true;
                            salida.println("OK Hola, " + nombre);

                        } else {

                            salida.println("ERR Identifícate con HOLA");
                        }

                    } else {

                        salida.println("ERR Identifícate con HOLA");
                    }

                } else {


                    if (mensaje.equals("RECORD")) {

                        salida.println(Servidor.consultarRecord());

                    }


                    else if (mensaje.equals("ADIOS")) {

                        salida.println("OK Hasta luego");
                        break;

                    }


                    else {

                        try {

                            int numeroCliente = Integer.parseInt(mensaje);

                            if (numeroCliente < 1 || numeroCliente > 100) {

                                salida.println("ERR Comando no válido");

                            } else {

                                intentos++;

                                if (numeroCliente < numero) {

                                    salida.println("MAYOR");

                                } else if (numeroCliente > numero) {

                                    salida.println("MENOR");

                                } else {

                                    salida.println("ACIERTO en " + intentos + " intentos");


                                    Servidor.actualizarRecord(intentos, nombre);


                                    Random random = new Random();
                                    numero = random.nextInt(100) + 1;
                                    intentos = 0;
                                }
                            }

                        } catch (NumberFormatException e) {

                            salida.println("ERR Comando no válido");

                        }
                    }
                }
            }

        } catch (Exception e) {



        } finally {

            try {

                cliente.close();

            } catch (Exception e) {



            }

            System.out.println("Cliente desconectado.");
        }
    }
}
