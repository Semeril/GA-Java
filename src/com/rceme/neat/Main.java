package com.rceme.neat;

import java.util.ArrayList;
import java.util.List;

import com.rceme.topology.Activation;

public class Main {
    public static void main(String[] args) {
        List<Object> a = new ArrayList<>();
        a.add("str");
        a.add('c');
        a.add(3);
        a.add(3.14);
        a.add(true);
        for (Object object : a) {
            if (object.getClass() == Boolean.class) {
                System.out.println(a.indexOf(object));
            }
        }
        System.out.println(Integer.parseInt("1") + 3.4);
    }
}
