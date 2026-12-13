package com.gobarber.domain.bases;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Classe base para Value Objects no domínio da aplicação.
 * Value Objects representam conceitos definidos pelos seus atributos,
 * devem ser imutáveis e comparados por valor (igualdade estrutural).
 */
public abstract class ValueObject<T extends ValueObject<T>> {

    /**
     * Retorna os componentes que definem a igualdade estrutural deste Value Object.
     * Subclasses devem sobrescrever este método com todos os campos relevantes.
     */
    protected List<Object> getEqualityComponents() {
        return Collections.emptyList();
    }

    /**
     * Verifica se outro Value Object do mesmo tipo possui exatamente os mesmos valores.
     */
    public boolean sameValueAs(T other) {
        if (other == null || !this.getClass().equals(other.getClass())) {
            return false;
        }
        return Objects.equals(this.getEqualityComponents(), other.getEqualityComponents());
    }

    /**
     * Garante que um valor não seja nulo, lançando a exceção de domínio informada.
     */
    protected static <V, X extends RuntimeException> V requireNonNull(V value, Supplier<X> exceptionSupplier) {
        if (value == null) {
            throw exceptionSupplier.get();
        }
        return value;
    }

    /**
     * Garante que um texto não seja nulo nem vazio/apenas espaços, retornando-o aparado.
     */
    protected static <X extends RuntimeException> String requireNonBlankTrimmed(
            String value,
            Supplier<X> exceptionSupplier
    ) {
        if (value == null) {
            throw exceptionSupplier.get();
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw exceptionSupplier.get();
        }
        return trimmed;
    }

    /**
     * Valida uma condição de domínio e lança a exceção fornecida caso falhe.
     */
    protected static <V, X extends RuntimeException> V requireThat(
            V value,
            Predicate<V> condition,
            Supplier<X> exceptionSupplier
    ) {
        if (condition == null || !condition.test(value)) {
            throw exceptionSupplier.get();
        }
        return value;
    }

    /**
     * Auxiliar para comparar dois valores {@link Comparable} com suporte a nulos.
     */
    protected static <C extends Comparable<C>> int compareNullable(C first, C second) {
        if (first == second) {
            return 0;
        }
        if (first == null) {
            return -1;
        }
        if (second == null) {
            return 1;
        }
        return first.compareTo(second);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !this.getClass().equals(obj.getClass())) {
            return false;
        }
        return sameValueAs((T) obj);
    }

    @Override
    public int hashCode() {
        List<Object> components = getEqualityComponents();
        if (components == null || components.isEmpty()) {
            return this.getClass().hashCode();
        }
        return Objects.hash(components.toArray());
    }

    @Override
    public String toString() {
        List<Object> components = getEqualityComponents();
        if (components == null || components.isEmpty()) {
            return this.getClass().getSimpleName() + "[]";
        }
        return this.getClass().getSimpleName() + components;
    }
}
