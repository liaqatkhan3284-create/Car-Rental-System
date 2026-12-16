package com.carrental.interfaces;

import com.carrental.exception.DatabaseOperationException;
import java.util.List;

public interface IDataRepository<T> {
    void add(T entity) throws DatabaseOperationException;
    void update(T entity) throws DatabaseOperationException;
    void delete(int id) throws DatabaseOperationException;
    T getById(int id) throws DatabaseOperationException;
    List<T> getAll() throws DatabaseOperationException;
}
