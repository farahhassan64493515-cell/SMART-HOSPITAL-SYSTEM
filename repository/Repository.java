package repository;

import java.util.List;

/*
T (Type): A placeholder for whatever model class is being stored
ID (Identifier): A placeholder for the type of that model's primary key (String like "P-1001" or Integer)
*/
public interface Repository<T, ID> {
    void save(T entity);
    T findById(ID id);
    List<T> findAll();
    boolean deleteById(ID id);
    boolean searchById(ID id);
}
