package br.com.mchaves.dao.generic.jpa;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

// TROCADO PARA JAKARTA
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import br.com.mchaves.dao.Persistente;
import br.com.mchaves.exceptions.DAOException;
import br.com.mchaves.exceptions.MaisDeUmRegistroException;
import br.com.mchaves.exceptions.TableException;
import br.com.mchaves.exceptions.TipoChaveNaoEncontradaException;

public abstract class GenericJpaDAO <T extends Persistente, E extends Serializable> implements IGenericJapDAO <T,E> {

    protected EntityManagerFactory entityManagerFactory;
    protected EntityManager entityManager;
    private Class<T> persistenteClass;
    private String persistenceUnitName; // NOVO: Para guardar o nome da unidade (Vendas ou Estoque)

    // CONSTRUTOR ATUALIZADO
    public GenericJpaDAO(Class<T> persistenteClass, String persistenceUnitName) {
        this.persistenteClass = persistenteClass;
        this.persistenceUnitName = persistenceUnitName;
    }

    @Override
    public T cadastrar(T entity) throws TipoChaveNaoEncontradaException, DAOException {
        openConnection();
        entityManager.persist(entity);
        entityManager.getTransaction().commit();
        closeConnection();
        return entity;
    }

    @Override
    public void excluir(T entity) throws DAOException {
        openConnection();
        entity = entityManager.merge(entity);
        entityManager.remove(entity);
        entityManager.getTransaction().commit();
        closeConnection();
    }

    @Override
    public T alterar(T entity) throws TipoChaveNaoEncontradaException, DAOException {
        openConnection();
        entity = entityManager.merge(entity);
        entityManager.getTransaction().commit();
        closeConnection();
        return entity;
    }

    @Override
    public T consultar(E valor) throws MaisDeUmRegistroException, TableException, DAOException {
        openConnection();
        T entity = entityManager.find(this.persistenteClass, valor);
        closeConnection(); // Consulta não precisa de commit, mas precisa fechar
        return entity;
    }

    @Override
    public Collection<T> buscarTodos() throws DAOException {
        openConnection();
        List<T> list =
                entityManager.createQuery(getSelectSql(), this.persistenteClass).getResultList();
        closeConnection();
        return list;
    }

    protected void openConnection() {
        // AGORA ELE USA O NOME DINÂMICO
        entityManagerFactory = Persistence.createEntityManagerFactory(this.persistenceUnitName);
        entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
    }

    protected void closeConnection() {
        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }

    private String getSelectSql() {
        return "SELECT obj FROM " + this.persistenteClass.getSimpleName() + " obj";
    }
}