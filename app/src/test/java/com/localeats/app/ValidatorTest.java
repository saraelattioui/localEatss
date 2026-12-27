package com.localeats.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class ValidatorTest {
    @Test public void name(){ assertTrue(Validator.name("Dar Sara")); assertFalse(Validator.name(" a ")); }
    @Test public void phone(){ assertTrue(Validator.phone("+212 600000000")); assertFalse(Validator.phone("abc")); }
}
