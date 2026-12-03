package persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import model.Identificable;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Patron Adapter: adapta la API de Gson (toJson / fromJson, clase existente que no
 * podemos modificar) a la interfaz AlmacenamientoDatos que espera nuestro sistema.
 */
public class GsonJsonAdapter<T extends Identificable> implements AlmacenamientoDatos<T> {

    private final Gson gson;      // servicio existente (adaptee)
    private final Path archivo;
    private final Type tipoLista;

    public GsonJsonAdapter(String rutaArchivo, Class<T> tipo) {
        this.archivo = Path.of(rutaArchivo);
        this.tipoLista = TypeToken.getParameterized(List.class, tipo).getType();
        // Primeras lambdas del proyecto: conversion de LocalDate a texto ISO y viceversa
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class,
                        (JsonSerializer<LocalDate>) (fecha, t, ctx) -> new JsonPrimitive(fecha.toString()))
                .registerTypeAdapter(LocalDate.class,
                        (JsonDeserializer<LocalDate>) (json, t, ctx) -> LocalDate.parse(json.getAsString()))
                .create();
    }

    /** Agrega el registro al archivo; rechaza ids repetidos. */
    @Override
    public void guardar(T item) {
        List<T> lista = cargarTodos();
        if (lista.stream().anyMatch(x -> x.getId().equals(item.getId()))) {
            throw new IllegalArgumentException("Ya existe un registro con id " + item.getId());
        }
        lista.add(item);
        escribir(lista);
    }

    /** Lee todos los registros del archivo (lista vacía si el archivo aún no existe). */
    @Override
    public List<T> cargarTodos() {
        if (!Files.exists(archivo)) {
            return new ArrayList<>();
        }
        try (Reader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            List<T> lista = gson.fromJson(lector, tipoLista);
            return lista == null ? new ArrayList<>() : new ArrayList<>(lista);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + archivo, e);
        } catch (JsonParseException e) {
            throw new IllegalStateException("El archivo " + archivo
                    + " no tiene un formato JSON válido. Corrígelo o bórralo para empezar de nuevo.", e);
        }
    }

    /** Reemplaza el registro con el mismo id; falla si no existe. */
    @Override
    public void actualizar(T item) {
        List<T> lista = cargarTodos();
        if (lista.stream().noneMatch(x -> x.getId().equals(item.getId()))) {
            throw new NoSuchElementException("No existe un registro con id " + item.getId());
        }
        lista.replaceAll(x -> x.getId().equals(item.getId()) ? item : x);
        escribir(lista);
    }

    /** Elimina el registro con ese id; falla si no existe. */
    @Override
    public void eliminar(String id) {
        List<T> lista = cargarTodos();
        boolean eliminado = lista.removeIf(x -> x.getId().equals(id));
        if (!eliminado) {
            throw new NoSuchElementException("No existe un registro con id " + id);
        }
        escribir(lista);
    }

    private void escribir(List<T> lista) {
        try {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
            try (Writer escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8)) {
                gson.toJson(lista, tipoLista, escritor);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo escribir " + archivo, e);
        }
    }
}
