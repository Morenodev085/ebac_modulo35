package br.com.mchaves.dao.jpa;

import br.com.mchaves.dao.generic.jpa.GenericJpaDAO;
import br.com.mchaves.domain.jpa.ClienteJpa;

/**
 * @author rodrigo.pires
 *
 */
public class ClienteJpaDAO extends GenericJpaDAO<ClienteJpa, Long> implements IClienteJpaDAO {

    // AGORA O CONSTRUTOR RECEBE O NOME DA UNIDADE
    public ClienteJpaDAO(String persistenceUnitName) {
        // Passa a classe e o nome da unidade (VendasUnit ou VendasUnit2) para o pai
        super(ClienteJpa.class, persistenceUnitName);
    }

}