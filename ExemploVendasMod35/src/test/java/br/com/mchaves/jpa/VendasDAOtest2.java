package br.com.mchaves.jpa;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import br.com.mchaves.dao.jpa.ClienteJpaDAO;
import br.com.mchaves.dao.jpa.IClienteJpaDAO;
import br.com.mchaves.dao.jpa.IVendaJpaDAO;
import br.com.mchaves.dao.jpa.VendaJpaDAO;
import br.com.mchaves.domain.jpa.ClienteJpa;
import br.com.mchaves.domain.jpa.VendaJpa;
import br.com.mchaves.domain.jpa.VendaJpa.Status;
import br.com.mchaves.exceptions.DAOException;
import br.com.mchaves.exceptions.TipoChaveNaoEncontradaException;

public class VendasDAOtest2 {

    private IVendaJpaDAO vendaDao;
    private IClienteJpaDAO clienteDao;
    private ClienteJpa cliente;

    @Before
    public void init() throws TipoChaveNaoEncontradaException, DAOException {
        // IMPORTANTE: Use o nome que você definiu no persistence.xml para a base 2
        String persistenceUnit = "VendasUnit2";

        this.vendaDao = new VendaJpaDAO(persistenceUnit);
        this.clienteDao = new ClienteJpaDAO(persistenceUnit);

        // Criando um cliente para a venda (necessário para o merge no DAO)
        this.cliente = criarCliente();
        clienteDao.cadastrar(cliente);
    }

    @After
    public void end() throws DAOException {
        // Limpeza opcional após o teste
    }

    @Test
    public void cadastrarVendaNaBase2() throws TipoChaveNaoEncontradaException, DAOException {
        VendaJpa venda = new VendaJpa();
        venda.setCodigo("V_BASE2_TESTE");
        venda.setCliente(this.cliente);
        venda.setDataVenda(Instant.now());
        venda.setStatus(Status.INICIADA);
        venda.setValorTotal(BigDecimal.TEN);

        VendaJpa retorno = vendaDao.cadastrar(venda);

        assertNotNull(retorno);
        assertNotNull(retorno.getId());
        System.out.println("Venda salva com sucesso no Banco 2!");
    }

    private ClienteJpa criarCliente() {
        ClienteJpa cliente = new ClienteJpa();
        cliente.setCpf(12345678901L);
        cliente.setNome("Moreno Teste Base 2");
        cliente.setEndereco("Rua de Teste");
        cliente.setCidade("Rio de Janeiro");
        cliente.setEstado("RJ");
        cliente.setTelefone(2199999999L);
        return cliente;
    }
}