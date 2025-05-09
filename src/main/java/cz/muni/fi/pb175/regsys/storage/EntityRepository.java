package cz.muni.fi.pb175.regsys.storage;

import cz.muni.fi.pb175.regsys.Main;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public abstract class EntityRepository<T> implements Serializable {
    protected final Set<T> entities;

    protected EntityRepository() {
        this(new HashSet<>());
    }

    protected EntityRepository(Collection<T> entities) {
        this.entities = new HashSet<>(entities);
    }

    protected static <T, R extends EntityRepository<T>> R deserialize(String filename, Function<Set<T>, R> factory) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            Set<T> entitySet = (Set<T>) ois.readObject();
            System.out.println("Deserialized [" + filename + "]");
            return factory.apply(entitySet);
        } catch (IOException | ClassNotFoundException e) {
            // e.printStackTrace();
            Main.showExceptionAlert(e);
            return null;
        }
    }

    protected void serialize(String filename) {
        try {
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename));
            oos.writeObject(entities);
            System.out.println("Serialized [" + getClass().getSimpleName() + "]");
        } catch (IOException e) {
            e.printStackTrace();
            Main.showExceptionAlert(e);
        }
    }

    public void addEntity(T entity) {
        this.entities.add(entity);
    }

    public List<T> getEntities() {
        return List.copyOf(entities);
    }

    public void removeEntity(Predicate<T> matcher) {
        entities.removeIf(matcher);
    }

    public Collection<T> findAll(Predicate<T> matcher) {
        return entities.stream().filter(matcher).collect(Collectors.toSet());
    }

    public Optional<T> findOne(Predicate<T> matcher) {
        return entities.stream().filter(matcher).findAny();
    }
}
