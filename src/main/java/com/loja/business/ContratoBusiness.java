package com.loja.business;

import com.loja.business.interfaces.IContratoBusiness;
import com.loja.business.interfaces.IItemBusiness;
import com.loja.business.interfaces.IMultaBusiness;
import com.loja.business.interfaces.IUsuarioBusiness;
import com.loja.exceptions.BusinessException;
import com.loja.model.Cliente;
import com.loja.model.ContratoAluguel;
import com.loja.model.Item;
import com.loja.model.Multa;
import com.loja.repositories.interfaces.IContratoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import java.time.ZoneId;

public class ContratoBusiness implements IContratoBusiness {

    private static final String STATUS_ATIVO = "ATIVO";
    private final IContratoRepository repo;
    private final IItemBusiness itemBusiness;
    private final IUsuarioBusiness usuarioBusiness;
    private final IMultaBusiness multaBusiness;

    public ContratoBusiness(IContratoRepository repo, IItemBusiness itemBusiness, IUsuarioBusiness usuarioBusiness, IMultaBusiness multaBusiness) {
        this.repo = repo;
        this.itemBusiness = itemBusiness;
        this.usuarioBusiness = usuarioBusiness;
        this.multaBusiness = multaBusiness;
    }

    @Override
    public ContratoAluguel registrarAluguel(String clienteId, String itemId, LocalDate dataRetirada, LocalDate dataPrevDevolucao) {
        Cliente cliente = (Cliente) usuarioBusiness.buscarPorId(clienteId);
        if (cliente == null) {
            throw new BusinessException("Cliente não encontrado.");
        }
        if (cliente.isInadimplente()) {
            throw new BusinessException("Cliente inadimplente. Quite as multas pendentes para realizar um novo aluguel.");
        }
        if (multaBusiness.possuiMultaPendente(clienteId)) {
            throw new BusinessException("Cliente Inadimplente. Quite as multas pendentes para realizar um novo aluguel.");
        }

        Item item = itemBusiness.buscar(itemId);
        if (item == null) {
            throw new BusinessException("Item não encontrado.");
        }
        if (!item.getStatus().equalsIgnoreCase("DISPONIVEL")) {
            throw new BusinessException("Item indisponível para aluguel. Status atual: " + item.getStatus());
        }

        long dias = java.time.temporal.ChronoUnit.DAYS.between(dataRetirada, dataPrevDevolucao);
        BigDecimal valorTotal = item.getTaxaDiaria().multiply(BigDecimal.valueOf(dias));
        item.setStatus("ALUGADO");

        ContratoAluguel contrato = new ContratoAluguel(
                null,
                cliente,
                item,
                dataRetirada,
                dataPrevDevolucao,
                null,           // ainda não devolvido
                valorTotal,
                STATUS_ATIVO
        );

        cliente.setHistorico(true);
        item.setHistorico(true);

        repo.registrarAluguel(contrato);
        return contrato;
    }

    @Override
    public ContratoAluguel buscar(String id) {
        return repo.buscar(id);
    }

    @Override
    public ContratoAluguel processarDevolucao(String contratoId) {
        ContratoAluguel contrato = repo.buscar(contratoId);
        if (contrato == null) {
            throw new BusinessException("Contrato não encontrado.");
        }
        if (!contrato.getStatus().equalsIgnoreCase(STATUS_ATIVO)) {
            throw new BusinessException("Este contrato não está ativo.");
        }

        contrato.setDataEfetivaDevolucao(LocalDate.now(ZoneId.of("America/Sao_Paulo")));
        contrato.setStatus("ENCERRADO");

        // libera o item de volta para disponível
        contrato.getItem().setStatus("DISPONIVEL");

        Multa multa = multaBusiness.montarMulta(contrato);
        if (!repo.registrarDevolucao(contrato, multa)) {
            throw new BusinessException("Contrato não encontrado.");
        }
        return contrato;
    }

    @Override
    public Map<String, ContratoAluguel> listarAtivos() {
        return repo.listar(STATUS_ATIVO);
    }

    @Override
    public Map<String, ContratoAluguel> listarPorCliente(String clienteId) {
        Cliente cliente = (Cliente) usuarioBusiness.buscarPorId(clienteId);
        if (cliente == null) {
            return Collections.emptyMap();
        }
        return repo.listar(cliente);
    }

    @Override
    public Map<String, ContratoAluguel> listar() {
        return repo.listar();
    }

    @Override
    public void atualizar(ContratoAluguel contrato) {
        repo.atualizar(contrato);
    }
}