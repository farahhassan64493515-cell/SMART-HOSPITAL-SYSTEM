package repository;

import java.io.Serializable;

import model.Identifiable;

public interface FileRepository<T extends Identifiable<ID> & Serializable, ID> {

}
