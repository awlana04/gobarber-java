package com.gobarber.inmemory;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import com.gobarber.domain.entities.User;
import com.gobarber.domain.interfaces.IUserRepository;

public class InMemoryUserRepository implements IUserRepository {
  public final List<User> items = new LinkedList<>();

  @Override
  public Optional<User> findById(String id) {
    return items.stream().filter(user -> user.getId().equals(id)).findFirst();
  }

  @Override
  public Optional<User> findByEmail(String email) {
    return items.stream().filter(user -> user.email.value.equals(email)).findFirst();
  }

  @Override
  public User save(User user) {
    items.add(user);
    return user;
  }
}
