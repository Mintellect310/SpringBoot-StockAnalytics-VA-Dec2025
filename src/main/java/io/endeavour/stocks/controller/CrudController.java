package io.endeavour.stocks.controller;

import io.endeavour.stocks.StockException;
import io.endeavour.stocks.entity.crud.Person;
import io.endeavour.stocks.service.CrudService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(value = "/crud")
public class CrudController {

    private static final Logger LOGGER = LoggerFactory.getLogger(CrudController.class);

    @Autowired
    CrudService crudService;

    @GetMapping(value = "/getAllPersons")
    public List<Person> getAllPersons(){
        return crudService.getAllPersons();
    }

    @GetMapping(value = "/getPerson")
    public ResponseEntity<Person> getPerson(@RequestParam(value = "personID") Optional<Integer> personIDOptional){
        if(personIDOptional.isPresent()){
            return ResponseEntity.of(crudService.getPerson(personIDOptional.get())) ;
        }else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Person ID is not present");
        }
    }

    @PostMapping(value = "/insertPerson")
    public Person insertPerson(@RequestBody Optional<Person> personOptional){
        if(personOptional.isPresent()){
            return crudService.insertPerson(personOptional.get());
        }else{
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Person object to be inserted was not sent");
        }
    }

    @PutMapping(value = "/updatePerson")
    public Person updatePerson(@RequestParam(name = "personID") int personID,
                               @RequestBody Optional<Person> optionalPerson){
        if(optionalPerson.isPresent()){
            if(optionalPerson.get().getPersonID()==personID){
                return crudService.updatePerson(optionalPerson.get(), personID);
            }else{
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Person ID does not match the personID field in the object sent");
            }
        }else{
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Person object to be updated was not sent");
        }
    }

    @DeleteMapping(value = "/deletePerson")
    public ResponseEntity<?> deletePerson(@RequestParam(value = "personID") Optional<Integer> personIDOptional){
        if(personIDOptional.isPresent()){
            crudService.removePerson(personIDOptional.get());
            Optional<Person> checkOptional = crudService.getPerson(personIDOptional.get());
            if(!checkOptional.isPresent()){
                return new ResponseEntity<>("Person ID {}"+personIDOptional.get()+" deleted successfully", HttpStatus.OK);
            }else{
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Somehow, not able to delete the record");
            }
        }else{
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Person ID was not sent for the Delete operation");
        }
    }

    @ExceptionHandler({StockException.class})
    public ResponseEntity<?> handleExceptions(Exception e){
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

}
