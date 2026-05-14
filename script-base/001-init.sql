DROP DATABASE IF EXISTS frameworktest;

CREATE DATABASE frameworktest;

\c frameworktest;

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE
);