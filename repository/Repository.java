package repository;
/*
T (Type): A placeholder for whatever model class is being stored (e.g., Patient, Doctor, User).
ID (Identifier): A placeholder for the type of that model's primary key (e.g., String like "P-1001" or Integer)
*/
public interface Repository<T, ID> {

}

/*
"Repository is a general interface that lists basic save, find, and delete actions without caring 
where the data is stored. FileRepository is a class that implements this interface to save and load 
data using files. Because the rest of the app only talks to Repository, we can easily add new storage 
types later (like a database or memory storage) just by creating a new class that implements 
Repository—without touching any existing code."
*/

/*
"Repository is a general interface for storing and retrieving data, while FileRepository is the 
specific class that handles saving data to files. By having our services talk only to the Repository 
interface instead of FileRepository directly, we follow the Dependency Inversion and Open/Closed 
principles. If we ever want to switch to a different storage method—like an in-memory repository for 
testing or a real database later—we just add a new class that implements Repository without changing 
our business logic." 
*/
