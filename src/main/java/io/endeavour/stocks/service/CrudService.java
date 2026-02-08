package io.endeavour.stocks.service;

import io.endeavour.stocks.StockException;
import io.endeavour.stocks.entity.crud.Person;
import io.endeavour.stocks.repository.crud.PersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CrudService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CrudService.class);

    PersonRepository personRepository;

    @Autowired
    public CrudService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public List<Person> getAllPersons() {
        return personRepository.findAll();
    }

    public Optional<Person> getPerson(Integer personID) {
        return personRepository.findById(personID);
    }

    public Person insertPerson(Person person) {
        if(person.getAddressList() != null && !person.getAddressList().isEmpty()) {
            person.getAddressList().forEach(address -> {
                address.setPerson(person);
            });
        }
        return personRepository.save(person);
    }

    public Person updatePerson(int personID, Person person) {
        if(personRepository.existsById(personID)) {
            return insertPerson(person);
        } else {
            throw new StockException("Person ID to be updated does not exist in the database");
        }
    }

    public void removePerson(Integer personID) {
        if(personRepository.existsById(personID)) {
            personRepository.deleteById(personID);
        } else {
            throw new StockException("Person ID to be deleted does not exist in the database");
        }
    }
}
