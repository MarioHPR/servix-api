package com.oficina.dos.guri.api.controller;

import com.oficina.dos.guri.api.dto.Cliente;
import com.oficina.dos.guri.api.dto.request.VeiculoRequest;
import com.oficina.dos.guri.api.dto.response.VeiculoResponse;
import com.oficina.dos.guri.api.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> buscarClientePorId(@PathVariable Long id) {
        Cliente cliente = clienteService.buscarClientePorId(id);
        return ResponseEntity.ok(cliente);
    }

    @GetMapping
    public ResponseEntity<Iterable<Cliente>> listarClientes() {
        Iterable<Cliente> clientes = clienteService.listarClientes();
        return ResponseEntity.ok(clientes);
    }

    @PostMapping
    public ResponseEntity<Cliente> salvarCliente(@Valid @RequestBody Cliente cliente) {
        Cliente clienteSalvo = clienteService.salvarCliente(cliente);
        return ResponseEntity.ok(clienteSalvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cliente> atualizarCliente(@PathVariable Long id, @Valid @RequestBody Cliente cliente) {
        Cliente clienteAtualizado = clienteService.atualizarCliente(id, cliente);
        return ResponseEntity.ok(clienteAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarCliente(@PathVariable Long id) {
        clienteService.deletarCliente(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{clienteId}/veiculo/{veiculoId}")
    public ResponseEntity<VeiculoResponse> buscarVeiculoDoCliente(@PathVariable Long clienteId, @PathVariable Long veiculoId) {
        VeiculoResponse veiculo = clienteService.buscarVeiculoParaCliente(clienteId, veiculoId);
        return ResponseEntity.ok(veiculo);
    }

    @GetMapping("/{clienteId}/veiculos")
    public ResponseEntity<Iterable<VeiculoResponse>> listarVeiculosDoCliente(@PathVariable Long clienteId) {
        Iterable<VeiculoResponse> veiculos = clienteService.listarVeiculosParaCliente(clienteId);
        return ResponseEntity.ok(veiculos);
    }

    @PostMapping("/{clienteId}/veiculo")
    public ResponseEntity<VeiculoResponse> cadastrarVeiculoParaCliente(@PathVariable Long clienteId, @RequestBody VeiculoRequest request) {
        VeiculoResponse veiculo = clienteService.cadastrarVeiculoParaCliente(clienteId, request);
        return ResponseEntity.ok(veiculo);
    }

    @PutMapping("/{clienteId}/veiculo/{veiculoId}")
    public ResponseEntity<VeiculoResponse> atualizarVeiculoDoCliente(@PathVariable Long clienteId, @PathVariable Long veiculoId, @RequestBody VeiculoRequest request) {
        VeiculoResponse veiculo = clienteService.atualizarVeiculoParaCliente(clienteId, veiculoId, request);
        return ResponseEntity.ok(veiculo);
    }

    @DeleteMapping("/{clienteId}/veiculo/{veiculoId}")
    public ResponseEntity<Void> deletarVeiculoDoCliente(@PathVariable Long clienteId, @PathVariable Long veiculoId) {
        clienteService.deletarVeiculoParaCliente(clienteId, veiculoId);
        return ResponseEntity.noContent().build();
    }

}
