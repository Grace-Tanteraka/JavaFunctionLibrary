package services;

import java.util.ArrayList;
import java.util.List;

import dao.GenericDao;
import models.Users;

public class UsersServices {
    public static void save(Users user) throws Exception {
        GenericDao.save(user);
    }

    public static Users findById(Integer id) throws Exception {
        return (Users) GenericDao.findById(Users.class, id);
    }

    public static void delete(Users user) throws Exception {
        GenericDao.delete(user);
    }

    public static void update(Users user) throws Exception {
        GenericDao.update(user);
    }

    public static List<Users> findAll() throws Exception {
        List<Users> users = new ArrayList<>();
        List<Object> objects = GenericDao.findAll(new Users());
        for (Object obj : objects) {
            users.add((Users) obj);
        }
        return users;
    }

    public static List<Users> find(Users example) throws Exception {
        List<Users> users = new ArrayList<>();
        List<Object> objects = GenericDao.find(example);
        for (Object obj : objects) {
            users.add((Users) obj);
        }
        return users;
    }
}
