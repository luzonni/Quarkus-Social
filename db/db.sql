create database quarkus-social;

create table users (
    id bigserial not null primary key,
    name varchar(100) not null,
    age integer not null
);

create table Posts (
    id bigserial not null primary key,
    content varchar(150) not null,
    datetime timestamp not null,
    user_id bigint not null references users(id)
);

create table Followers (
    id bigserial not null primary key,
    user_id bigint not null references users(id),
    follower_id bigint not null references users(id)
);
