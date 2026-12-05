package com.ejemplo.tools;

public class Session {
    public static int clienteId;
    public static boolean admin;

    public static void clear() {
        clienteId = 0;
        admin = false;
    }
}