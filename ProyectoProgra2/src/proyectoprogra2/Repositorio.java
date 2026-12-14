/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectoprogra2;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/**
 *
 * @author Usuario
 */
public class Repositorio<T extends Describible> implements Iterable<T> {

    private final ArrayList<T> elementos = new ArrayList<>();

    public void agregar(T elemento) {
        elementos.add(elemento);
    }

    public void agregarTodos(List<? extends T> lista) {
        elementos.addAll(lista);
    }

    public T buscar(String texto) {
        for (T elemento : elementos) {
            if (elemento.getResumen().toLowerCase().contains(texto.toLowerCase())) {
                return elemento;
            }
        }
        return null;
    }

    public void ordenar(Comparator<T> criterio) {
        elementos.sort(criterio);
    }

    public int cantidad() {
        return elementos.size();
    }

    @Override
    public Iterator<T> iterator() {
        return elementos.iterator();
    }
}
