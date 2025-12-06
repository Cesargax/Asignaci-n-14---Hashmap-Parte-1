
package estructuras;

import java.util.Iterator;
import java.util.LinkedList;

/**
 *
 * @author cesar
 */


/**
 * Implementación de una tabla hash con encadenamiento separado.
 * @param <K> tipo de la clave
 * @param <V> tipo del valor
 */
public class TablaHash<K, V> implements Diccionario<K, V> {

    /** Clase interna Nodo: almacena un par clave-valor */
    private class Nodo {
        K key;
        V value;

        Nodo(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    // Atributos principales
    private LinkedList<Nodo>[] tabla; 
    private int size;                 
    private int capacidad;            
    private static final double FACTOR_CARGA_MAX = 0.75;

    @SuppressWarnings("unchecked")
    public TablaHash() {
        this.capacidad = 11;
        this.tabla = (LinkedList<Nodo>[]) new LinkedList[capacidad];
        this.size = 0;
        for (int i = 0; i < capacidad; i++) {
            tabla[i] = new LinkedList<>();
        }
    }

    /** Calcula el índice hash seguro (positivo) */
    private int hash(K key) {
        return (key.hashCode() & 0x7fffffff) % capacidad;
    }

    @Override
    public void put(K key, V value) {
        if (key == null) throw new NullPointerException("La clave no puede ser null");

        int indice = hash(key);
        LinkedList<Nodo> bucket = tabla[indice];

        // Buscar si existe
        for (Nodo nodo : bucket) {
            if (nodo.key.equals(key)) {
                nodo.value = value; 
                return;
            }
        }

        // Insertar nuevo
        bucket.add(new Nodo(key, value));
        size++;

        // Verificar factor de carga
        if ((double) size / capacidad >= FACTOR_CARGA_MAX) {
            resize();
        }
    }

    @Override
    public V get(K key) {
        int indice = hash(key);
        LinkedList<Nodo> bucket = tabla[indice];

        for (Nodo nodo : bucket) {
            if (nodo.key.equals(key)) {
                return nodo.value;
            }
        }
        return null;
    }

    @Override
    public V remove(K key) {
        int indice = hash(key);
        LinkedList<Nodo> bucket = tabla[indice];

        Iterator<Nodo> it = bucket.iterator();
        while (it.hasNext()) {
            Nodo nodo = it.next();
            if (nodo.key.equals(key)) {
                V valor = nodo.value;
                it.remove();
                size--;
                return valor;
            }
        }
        return null;
    }

    @Override
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    @Override
    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        LinkedList<Nodo>[] tablaVieja = tabla;
        capacidad = capacidad * 2;
        tabla = (LinkedList<Nodo>[]) new LinkedList[capacidad];

        for (int i = 0; i < capacidad; i++) {
            tabla[i] = new LinkedList<>();
        }

        size = 0;

        for (LinkedList<Nodo> bucket : tablaVieja) {
            for (Nodo nodo : bucket) {
                put(nodo.key, nodo.value);
            }
        }
    }
}

