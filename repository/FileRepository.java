package repository;

import exception.DataPersistenceException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Identifiable;
import utility.Validator;

public class FileRepository<T extends Identifiable<ID> & Serializable, ID> implements Repository<T, ID> {
    private final String filePath;
    private final Map<ID, T> data;

    public FileRepository(String path){
        if(Validator.isEmpty(path)){
            throw new IllegalArgumentException("File path cannot be null or blank.");
        }
        this.filePath=path;
        data = new LinkedHashMap<>();//didn't use normal HashMap because this one also tracks the order data was added, while keeping the same complexities
        loadFromFile(); //load any data initially stored in the file
    }

    private void loadFromFile(){
        File file = new File(filePath); 
        if (!file.exists() || file.length() == 0) {
            return; // file doesn't exist or file is empty, so nothing loaded and 'data' map is kept empty
        }
        /*
        use 'try' for 2 reasons:
        - to check for exceptions
        - to ensure the file is automatically closed after loading evne if an exception occurs
        */
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            @SuppressWarnings("unchecked") //tells the Java compiler not to show an "unchecked cast" warning on the next line, because Java erases generic types (<ID, T>) at runtime and cannot verify them automatically when deserializing
            Map<ID, T> loaded = (Map<ID, T>) ois.readObject(); //ois.readObject() reads the serialized object from the file (returned as a generic Object), and (Map<ID, T>) casts it back to your Map type so you can access its keys and values
            if(loaded!=null){
                data.clear();
                data.putAll(loaded); //copies every saved (ID, Entity) pair from the file into the in-memory
            }
        }catch(IOException | ClassNotFoundException e){
            //wrap the low-level checked exception (e) inside the custom unchecked DataPersistenceException with a clear message showing which file failed, so higher layers (like the GUI) can display a clean error alert without needing throws IOException everywhere
            throw new DataPersistenceException("Failed to load data from " + filePath, e);
        }
        //IOException: A disk/file error happened (e.g., permission denied, corrupted file header, unplugged drive)
        //ClassNotFoundException: The saved file contains a class that no longer exists or was renamed in your project.
    }

    private void saveToFile() {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        File tempFile = new File(filePath + ".tmp"); //use a temporary file to avoid destroying the original data if an error occurs
        try {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tempFile))) {
                oos.writeObject(data);
            } // oos closes and unlocks tempFile here before moving
            Files.move(tempFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(tempFile.toPath());
            } catch (IOException _) {
                // ignore cleanup failure so the original DataPersistenceException is preserved
            }
            throw new DataPersistenceException("Failed to save data to " + filePath, e);
        }
    }
    
    @Override
    public synchronized void save(T entity){ //acts as both save and update
        if(entity==null || entity.getId() == null){
            throw new IllegalArgumentException("Entity and entity ID cannot be null.");
        }
        T previous = data.put(entity.getId(), entity);
        try {
            saveToFile();
        } catch (DataPersistenceException e) {
            //roll back in-memory map so it stays in sync with disk
            if (previous != null) {
                data.put(entity.getId(), previous);
            } else {
                data.remove(entity.getId());
            }
            throw e;
        }
    }

    @Override
    public synchronized List<T> findAll(){ //return list of all objects of this entity stored in the file
        return new ArrayList<>(data.values());
    }

    @Override
    public synchronized boolean deleteById(ID id){
        if(id==null || data.get(id)==null){
            return false;
        }
        else{
            T removed = data.remove(id);
            try {
                saveToFile();
            } catch (DataPersistenceException e) {
                //roll back in-memory map so it stays in sync with disk
                data.put(id, removed);
                throw e;
            }
            return true;
        }
    }

    @Override
    public synchronized T findById(ID id){ //checks entity exitence and returns it
        if(id==null || !(data.containsKey(id))){
            return null;
        }
        return data.get(id);
    }

    @Override
    public synchronized boolean existsById(ID id){ //only checks existence without returning the entity
        return (id != null) && (data.containsKey(id));
    }
}
