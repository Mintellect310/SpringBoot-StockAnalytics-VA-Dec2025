package io.endeavour.stocks.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@RestController
public class HelloWorldController {

    @GetMapping(value = "/hello")
    public String firstMethod(){
        return "Hello World";
    }

    @GetMapping(value = "/helloAgain")
    public String anotherHelloWorld(){
        return "Another Hello World";
    }

    @GetMapping(value = "/duplicateStr/{inputString}") //Path parameter
    public String duplicateString(@PathVariable(value = "inputString") String str){
        return str.concat(str);
    }

    @GetMapping(value = "/concatParams/{inputDate}/{inputString}") //2 path parameters being passed
    public String concatParameters(@PathVariable(value = "inputString") String str, //Annotations have attributes
                                   @PathVariable(value = "inputDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate someDate){
        return str + someDate.minusMonths(3);
    }

    @GetMapping(value = "/concatQueryParams/{inputString}") //inputString is Path parameter, inputDate is a Query parameter
    public String queryParamExample(@PathVariable(value = "inputString") String str,
                                    @RequestParam(value = "inputDate", required = true) @DateTimeFormat(pattern = "yyyy-MM-dd")  LocalDate someDate){
        return str + someDate.minusMonths(6);
    }

    @PostMapping(value = "/sortList/{inputString}")
    public List<String> sortList(@RequestBody List<String> inputList,
                                 @PathVariable(value = "inputString") String str){
        Collections.sort(inputList);
        return inputList;
    }

}
