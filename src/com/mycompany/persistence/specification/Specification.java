package com.mycompany.persistence.specification;

import java.util.List;

public interface Specification<T> {
    boolean isSatisfiedBy(T candidate);

    List<T> filterList(List<T> items);
}
