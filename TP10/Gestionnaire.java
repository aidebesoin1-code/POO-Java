// TP10/Gestionnaire.java
import java.util.Collection;
import java.util.HashMap;

public class Gestionnaire<T extends Identifiable> {

    private HashMap<String, T> elements;

    public Gestionnaire() {
        this.elements = new HashMap<>();
    }

    public HashMap<String, T> getElements() {
        return elements;
    }

    public void setElements(HashMap<String, T> elements) {
        this.elements = elements;
    }

    public void ajouter(T element) {
        if (elements.containsKey(element.getId())) {
            throw new IllegalArgumentException("Ajout refuse : l'id " + element.getId() + " existe deja.");
        }
        elements.put(element.getId(), element);
    }

    public T rechercher(String id) {
        return elements.get(id);
    }

    public void supprimer(String id) {
        if (elements.remove(id) == null) {
            System.out.println("Aucun element avec l'id " + id + ".");
        }
    }

    public Collection<T> lister() {
        return elements.values();
    }
}
