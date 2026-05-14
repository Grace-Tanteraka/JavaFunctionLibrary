package utils;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class GeneralisationUtils {
    public static String upperCaseFisrtLetter(String data) {
        return Character.toUpperCase(data.charAt(0)) + data.substring(1);
    }

    public static String lowerCaseFirstLetter(String data) {
        return Character.toLowerCase(data.charAt(0)) + data.substring(1);
    }

    public static String[] getColumnNames(Object example) throws Exception {
        String[] columns = null;
        Field[] fields = example.getClass().getDeclaredFields();
        columns = new String[fields.length];
        for (int i = 0; i < fields.length; i++) {
            columns[i] = fields[i].getName();
        }
        return columns;
    }

    public static Object[] getRowData(Object elem, String[] columns) throws Exception {
        Object[] rowData = new Object[columns.length];
        for (int i = 0; i < columns.length; i++) {
            try {
                Method getterMethod = elem.getClass()
                        .getMethod("get" + Character.toUpperCase(columns[i].charAt(0)) + columns[i].substring(1));
                rowData[i] = getterMethod.invoke(elem);
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                rowData[i] = "N/A";
                String message = "Methode get" + Character.toUpperCase(columns[i].charAt(0))
                        + columns[i].substring(1) + " is undefined";
                throw new Exception(message);
            }
        }
        return rowData;
    }
}
