package repository;

import java.io.Serializable;
import model.Identifiable;

public class FileRepository<T extends Identifiable<ID> & Serializable, ID> implements Repository<T, ID> {

}