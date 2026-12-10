package repository;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import model.Identifiable;

public class FileRepository<T extends Identifiable<ID> & Serializable, ID> implements Repository<T, ID> {
    private final String filePath;
    private final Map<ID, T> data;

    public FileRepository(String path){
        this.filePath=path;
        data = new LinkedHashMap<>();//didn't use normal HashMap because this one also tracks the order data was added, while keeping the same complexities
    }
    
    public void save(T entity){

    }
    public T findById(ID id){

    }
    public List<T> findAll(){

    }
    public boolean deleteById(ID id){

    }
    public boolean searchById(ID id){

    }
}