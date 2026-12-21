package com.grit.ideaplugins.jdoclink.sample;

import java.util.Map;


public class SampleClass<CS extends CharSequence> {

    public static SampleClass SINGLETON = new SampleClass("sample");

    private String argument;

    public static final long CACHE_TIME_IN_MS = 60_000;


    public SampleClass(String argument) {
        this.argument = argument;
    }


    public void init() {}


    public void takeVarArgsArgument(String... args) {}


    public void takeMapArgument(Map<String, Integer> map) {}


    public void takeArrayArgument(Integer[] integers) {}

    public void takeGenericArgument(CS genericArgument) {}
}
