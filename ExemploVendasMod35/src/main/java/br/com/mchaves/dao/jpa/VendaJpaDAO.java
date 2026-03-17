package br.com.mchaves.dao.jpa;

import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import br.com.mchaves.dao.generic.jpa.GenericJpaDAO;
import br.com.mchaves.domain.jpa.ClienteJpa;
import br.com.mchaves.domain.jpa.ProdutoJpa;
import br.com.mchaves.domain.jpa.VendaJpa;
import br.com.mchaves.exceptions.DAOException;
import br.com.mchaves.exceptions.TipoChaveNaoEncontradaException;

public class VendaJpaDAO extends GenericJpaDAO<VendaJpa, Long> implements IVendaJpaDAO {

    // AJUSTE: O construtor agora recebe a unidade de persistência
    public VendaJpaDAO(String persistenceUnitName) {
        super(VendaJpa.class, persistenceUnitName);
    }

    @Override
    public void finalizarVenda(VendaJpa venda) throws TipoChaveNaoEncontradaException, DAOException {
        super.alterar(venda);
    }

    @Override
    public void cancelarVenda(VendaJpa venda) throws TipoChaveNaoEncontradaException, DAOException {
        super.alterar(venda);
    }

    @Override
    public void excluir(VendaJpa entity) throws DAOException {
        throw new UnsupportedOperationException("OPERAÇÃO NÃO PERMITIDA");
    }

    @Override
    public VendaJpa cadastrar(VendaJpa entity) throws TipoChaveNaoEncontradaException, DAOException {
        try {
            // Usa o openConnection() do pai que já conhece o persistenceUnitName
            openConnection();

            entity.getProdutos().forEach(prod -> {
                // O entityManager aqui vem da classe pai
                ProdutoJpa prodJpa = entityManager.merge(prod.getProduto());
                prod.setProduto(prodJpa);
            });

            ClienteJpa cliente = entityManager.merge(entity.getCliente());
            entity.setCliente(cliente);

            entityManager.persist(entity);
            entityManager.getTransaction().commit();
            closeConnection();
            return entity;
        } catch (Exception e) {
            // Importante: se der erro, é bom fechar a conexão se ela estiver aberta
            closeConnection();
            throw new DAOException("ERRO SALVANDO VENDA ", e);
        }
    }

    @Override
    public VendaJpa consultarComCollection(Long id) {
        openConnection();

        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<VendaJpa> query = builder.createQuery(VendaJpa.class);
        Root<VendaJpa> root = query.from(VendaJpa.class);

        // Garante que o fetch traga os dados relacionados
        root.fetch("cliente");
        root.fetch("produtos");

        query.select(root).where(builder.equal(root.get("id"), id));
        TypedQuery<VendaJpa> tpQuery = entityManager.createQuery(query);
        VendaJpa venda = tpQuery.getSingleResult();

        closeConnection();
        return venda;
    }
}