package com.oficina.dos.guri.api.service;

import com.oficina.dos.guri.api.dto.Cliente;
import com.oficina.dos.guri.api.dto.request.VeiculoRequest;
import com.oficina.dos.guri.api.dto.response.VeiculoResponse;
import com.oficina.dos.guri.api.infra.mappers.ClienteMapper;
import com.oficina.dos.guri.api.model.ClienteEntity;
import com.oficina.dos.guri.api.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final VeiculoService veiculoService;

    public Cliente salvarCliente(Cliente cliente) {
        ClienteEntity clienteEntity = clienteMapper.toEntity(cliente);
        clienteEntity = clienteRepository.save(clienteEntity);
        return clienteMapper.toDto(clienteEntity); // Retorna o cliente salvo (pode incluir o ID gerado, por exemplo)
    }

    public Cliente atualizarCliente(Long id, Cliente cliente) {
        ClienteEntity clienteEntity = buscarPorId(id);
        ClienteEntity clienteAtualizado = clienteMapper.toEntity(cliente);
        clienteAtualizado.setId(clienteEntity.getId());
        clienteRepository.save(clienteAtualizado);
        return clienteMapper.toDto(clienteAtualizado);
    }

    public void deletarCliente(Long id) {
        ClienteEntity clienteEntity = buscarPorId(id);
        clienteRepository.delete(clienteEntity);
    }

    public Cliente buscarClientePorId(Long id) {
        ClienteEntity clienteEntity = buscarPorId(id);
        return clienteMapper.toDto(clienteEntity);
    }

    private ClienteEntity buscarPorId(Long id) {
        return clienteRepository.findById(id).orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
    }

    public List<Cliente> listarClientes() {
        List<ClienteEntity> clientes = clienteRepository.findAll();
        return clienteMapper.toDtoList(clientes);
    }

    public VeiculoResponse cadastrarVeiculoParaCliente(Long clienteId, VeiculoRequest request) {
        buscarPorId(clienteId);
        return veiculoService.cadastrarVeiculoParaCliente(clienteId, request);
    }

    public VeiculoResponse atualizarVeiculoParaCliente(Long clienteId, Long veiculoId, VeiculoRequest request) {
        buscarPorId(clienteId);
        return veiculoService.atualizarVeiculo(veiculoId, request);
    }

    public void deletarVeiculoParaCliente(Long clienteId, Long veiculoId) {
        buscarPorId(clienteId);
        veiculoService.deletarVeiculo(veiculoId);
    }

    public VeiculoResponse buscarVeiculoParaCliente(Long clienteId, Long veiculoId) {
        buscarPorId(clienteId);
        return veiculoService.buscarVeiculoPorId(veiculoId);
    }

    public List<VeiculoResponse> listarVeiculosParaCliente(Long clienteId) {
        buscarPorId(clienteId);
        return veiculoService.listarVeiculos(clienteId);
    }
}
