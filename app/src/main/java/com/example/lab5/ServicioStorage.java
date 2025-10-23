package com.example.lab5;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.lab5.entity.Servicio;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ServicioStorage {

    private static final String PREFS_NAME = "servicios_prefs";
    private static final String KEY_LISTA = "lista_servicios";

    public static void guardarServicios(Context context, List<Servicio> lista) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(lista);
        editor.putString(KEY_LISTA, json);
        editor.apply();
    }

    public static List<Servicio> cargarServicios(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_LISTA, null);
        Type type = new TypeToken<List<Servicio>>(){}.getType();
        return json == null ? new ArrayList<>() : new Gson().fromJson(json, type);
    }

    private static final String PREFS_HISTORIAL = "historial_pagos";

    public static void guardarHistorial(Context context, List<String> historial) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_HISTORIAL, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("size", historial.size());

        for (int i = 0; i < historial.size(); i++) {
            editor.putString("registro_" + i, historial.get(i));
        }

        editor.apply();
    }

    public static List<String> cargarHistorial(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_HISTORIAL, Context.MODE_PRIVATE);
        int size = prefs.getInt("size", 0);

        List<String> historial = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            historial.add(prefs.getString("registro_" + i, ""));
        }

        return historial;
    }

}

