package dao;

import java.lang.reflect.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;

import utils.DBConnection;
import utils.GeneralisationUtils;

public class GenericDao {

    public static void delete(Object o) throws Exception {
        Connection con = null;
        try {
            con = DBConnection.connect();
            delete(o, con);
        } catch (Exception e) {
            throw e;
        } finally {
            if (con != null)
                con.close();
        }
    }

    public static void delete(Object o, Connection con) throws Exception {
        if (o == null)
            throw new NullPointerException("Your object is null!");
        String tableName = GeneralisationUtils.lowerCaseFirstLetter(o.getClass().getSimpleName());

        String sql = "DELETE FROM " + tableName + " WHERE id = ?";

        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            Field idField = o.getClass().getDeclaredField("id");
            String getterMethodName = "get" + GeneralisationUtils.upperCaseFisrtLetter(idField.getName());
            Method getter = o.getClass().getMethod(getterMethodName);
            ps.setObject(1, getter.invoke(o));
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println(e.getMessage());
            for (StackTraceElement element : e.getStackTrace()) {
                System.err.println("\t at " + element);
            }
            throw new Exception("Error deleting object: " + e.getMessage());
        } finally {
            if (ps != null)
                ps.close();
        }
    }

    public static Object update(Object o) throws Exception {
        Connection con = null;
        try {
            con = DBConnection.connect();
            return update(o, con);
        } catch (Exception e) {
            throw e;
        } finally {
            if (con != null)
                con.close();
        }
    }

    public static Object update(Object o, Connection con) throws Exception {
        if (o == null)
            throw new NullPointerException("Your object is null!");
        String tableName = GeneralisationUtils.lowerCaseFirstLetter(o.getClass().getSimpleName());

        String sql = "UPDATE " + tableName + " SET ";

        PreparedStatement ps = null;
        try {
            List<Field> valuesNotNull = getFieldsNotNullValue(o);
            for (Field field : valuesNotNull) {
                // System.out.println(field.getName());
                if (field.getName().equals("id"))
                    continue;
                sql += field.getName() + " = ?";
            }
            sql += " WHERE id = ?";

            ps = con.prepareStatement(sql);
            int index = 1;
            for (int i = 0; i < valuesNotNull.size(); i++) {
                if (valuesNotNull.get(i).getName().equals("id"))
                    continue;
                ps.setObject(index++, valuesNotNull.get(i).get(o));
            }

            Field idField = o.getClass().getDeclaredField("id");
            //idField.setAccessible(true);
            String getterMethodName = "get" + GeneralisationUtils.upperCaseFisrtLetter(idField.getName());
            Method getter = o.getClass().getMethod(getterMethodName);
            ps.setObject(index, getter.invoke(o));

            ps.executeUpdate();

            return o;
        } catch (Exception e) {
            System.err.println(e.getMessage());
            for (StackTraceElement element : e.getStackTrace()) {
                System.err.println("\t at " + element);
            }
            throw new Exception("Error updating object : " + e.getMessage());
        }
    }

    public static List<Object> find(Object o) throws Exception {
        Connection con = null;
        try {
            con = DBConnection.connect();
            return find(o, con);
        } catch (Exception e) {
            throw e;
        } finally {
            if (con != null)
                con.close();
        }
    }

    public static List<Object> find(Object o, Connection con) throws Exception {
        if (o == null)
            throw new NullPointerException("Your object is null!");
        List<Object> list = new ArrayList<>();
        String tableName = GeneralisationUtils.lowerCaseFirstLetter(o.getClass().getSimpleName());
        String[] fieldNames = GeneralisationUtils.getColumnNames(o);

        String sql = "SELECT * FROM " + tableName + " WHERE 1 = 1";

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            List<Field> valuesNotNull = getFieldsNotNullValue(o);
            for (Field field : valuesNotNull) {
                sql += " AND " + field.getName() + " = ?";
            }

            ps = con.prepareStatement(sql);
            for (int i = 0; i < valuesNotNull.size(); i++) {
                ps.setObject(i + 1, valuesNotNull.get(i).get(o));
            }

            rs = ps.executeQuery();

            Class<?> clazz = o.getClass();
            while (rs.next()) {
                Object result = clazz.getDeclaredConstructor().newInstance();
                for (String fieldName : fieldNames) {
                    Field field = o.getClass().getDeclaredField(fieldName);
                    //field.setAccessible(true);
                    String setterMethodName = "set" + GeneralisationUtils.upperCaseFisrtLetter(field.getName());
                    // Pass the field type so it looks for setId(Integer) or setId(int)
                    Method setter = o.getClass().getMethod(setterMethodName, field.getType());
                    Object value = rs.getObject(field.getName());
                    setter.invoke(result, value);
                }
                list.add(result);
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
            for (StackTraceElement element : e.getStackTrace()) {
                System.err.println("\t at " + element);
            }
            throw new Exception("Error finding object: " + e.getMessage());
        } finally {
            if (rs != null)
                rs.close();
            if (ps != null)
                ps.close();
        }

        return list;
    }

    public static List<Object> findAll(Object o) throws Exception {
        Connection con = null;
        try {
            con = DBConnection.connect();
            return findAll(o, con);
        } catch (Exception e) {
            throw e;
        } finally {
            if (con != null)
                con.close();
        }
    }

    public static List<Object> findAll(Object o, Connection con) throws Exception {
        if (o == null)
            throw new NullPointerException("Your object is null!");
        List<Object> list = new ArrayList<>();
        String tableName = GeneralisationUtils.lowerCaseFirstLetter(o.getClass().getSimpleName());
        String[] fieldNames = GeneralisationUtils.getColumnNames(o);

        String sql = "SELECT * FROM " + tableName;

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            Class<?> clazz = o.getClass();
            while (rs.next()) {
                Object result = clazz.getDeclaredConstructor().newInstance();
                for (String fieldName : fieldNames) {
                    Field field = o.getClass().getDeclaredField(fieldName);
                    //field.setAccessible(true);
                    String setterMethodName = "set" + GeneralisationUtils.upperCaseFisrtLetter(field.getName());
                    // Pass the field type so it looks for setId(Integer) or setId(int)
                    Method setter = o.getClass().getMethod(setterMethodName, field.getType());
                    Object value = rs.getObject(field.getName());
                    setter.invoke(result, value);
                }
                list.add(result);
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
            for (StackTraceElement element : e.getStackTrace()) {
                System.err.println("\t at " + element);
            }
            throw new Exception("Error with findAll object: " + e.getMessage());
        } finally {
            if (rs != null)
                rs.close();
            if (ps != null)
                ps.close();
        }

        return list;
    }

    public static Object findById(Object o, Object id) throws Exception {
        Connection con = null;
        try {
            con = DBConnection.connect();
            return findById(o, id, con);
        } catch (Exception e) {
            throw e;
        } finally {
            if (con != null)
                con.close();
        }
    }

    public static Object findById(Object o, Object id, Connection con) throws Exception {
        if (o == null)
            throw new NullPointerException("Your object is null!");
        String tableName = GeneralisationUtils.lowerCaseFirstLetter(o.getClass().getSimpleName());
        String[] fieldNames = GeneralisationUtils.getColumnNames(o);

        String sql = "SELECT * FROM " + tableName + " WHERE id = ?";

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, id);
            rs = ps.executeQuery();

            Class<?> clazz = o.getClass();
            if (rs.next()) {
                Object result = clazz.getDeclaredConstructor().newInstance();
                for (String fieldName : fieldNames) {
                    Field field = o.getClass().getDeclaredField(fieldName);
                    //field.setAccessible(true);
                    String setterMethodName = "set" + GeneralisationUtils.upperCaseFisrtLetter(field.getName());
                    // Pass the field type so it looks for setId(Integer) or setId(int)
                    Method setter = o.getClass().getMethod(setterMethodName, field.getType());
                    Object value = rs.getObject(field.getName());
                    setter.invoke(result, value);
                }
                return result;
            } else {
                return null;
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
            for (StackTraceElement element : e.getStackTrace()) {
                System.err.println("\t at " + element);
            }
            throw new Exception("Error with findById object: " + e.getMessage());
        } finally {
            if (rs != null)
                rs.close();
            if (ps != null)
                ps.close();
        }
    }

    public static List<Field> getFieldsNotNullValue(Object o) throws Exception {
        Field[] allFields = o.getClass().getDeclaredFields();
        List<Field> results = new ArrayList<>();

        try {
            for (Field field : allFields) {
                //field.setAccessible(true);
                String getterMethodName = "get" + GeneralisationUtils.upperCaseFisrtLetter(field.getName());
                Method getter = o.getClass().getMethod(getterMethodName);
                Object test = getter.invoke(o);
                if (test != null)
                    results.add(field);
            }
        } catch (Exception e) {
            throw e;
        }

        return results;
    }
    
    public static Object save(Object o) throws Exception {
        Connection con = null;
        try {
            con = DBConnection.connect();
            return save(o, con);
        } catch (Exception e) {
            throw e;
        } finally {
            if (con != null)
                con.close();
        }
    }

    public static Object save(Object o, Connection con) throws Exception {
        if (o == null)
            throw new NullPointerException("Your object is null!");
        String tableName = GeneralisationUtils.lowerCaseFirstLetter(o.getClass().getSimpleName());
        String[] fields = GeneralisationUtils.getColumnNames(o);

        String columns = "";
        String values = "";
        for (int i = 0; i < fields.length; i++) {
            Field field = o.getClass().getDeclaredField(fields[i]);
            String getterMethodName = "get" + GeneralisationUtils.upperCaseFisrtLetter(field.getName());
            Method getter = o.getClass().getMethod(getterMethodName);
            if (field.getName().equals("id") && getter.invoke(o) == null)
                continue;
            columns += field.getName();
            values += "?";
            if (i < fields.length - 1) {
                columns += ", ";
                values += ", ";
            }
        }

        String sql = "INSERT INTO " + tableName + " (" + columns + ") VALUES (" + values + ")";

        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            int index = 1;
            for (int i = 0; i < fields.length; i++) {
                Field field = o.getClass().getDeclaredField(fields[i]);
                //field.setAccessible(true);

                String getterMethodName = "get" + GeneralisationUtils.upperCaseFisrtLetter(field.getName());
                Method getter = o.getClass().getMethod(getterMethodName);

                if (field.getName().equals("id") && getter.invoke(o) == null)
                    continue;
                
                
                ps.setObject(index++, getter.invoke(o));
            }
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                Object newId = rs.getInt(1);
                Field idField = o.getClass().getDeclaredField("id");
                Class<?> clazz = idField.getType();
                //idField.setAccessible(true);
                //idField.set(o, (int)newId);
                String setterMethodName = "set" + GeneralisationUtils.upperCaseFisrtLetter(idField.getName());
                // Pass the field type so it looks for setId(Integer) or setId(int)
                Method setter = o.getClass().getMethod(setterMethodName, clazz);
                setter.invoke(o, clazz.cast(newId));
            }
            return o;
        } catch (Exception e) {
            System.err.println(e.getMessage());
            for (StackTraceElement element : e.getStackTrace()) {
                System.err.println("\t at " + element);
            }
            throw new Exception("Error saving object: " + e.getMessage());
        } finally {
            if (ps != null)
                ps.close();
        }
    }


}
