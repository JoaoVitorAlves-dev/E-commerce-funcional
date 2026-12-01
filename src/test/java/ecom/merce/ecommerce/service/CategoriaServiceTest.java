package ecom.merce.ecommerce.service;

import ecom.merce.ecommerce.domain.exceptions.IdNotFoundException;
import ecom.merce.ecommerce.domain.repository.CategoriaRepository;
import ecom.merce.ecommerce.domain.repository.ProdutoRepository;
import ecom.merce.ecommerce.domain.service.CategoriaService;
import ecom.merce.ecommerce.dto.request.CategoriaRequest;
import ecom.merce.ecommerce.dto.response.CategoriaResponse;
import ecom.merce.ecommerce.entity.Categoria;
import ecom.merce.ecommerce.mapper.CategoriaMapper;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private CategoriaService service;

    @Nested
    class BuscarPorId {

        @Test
        void buscarPorId_valido() {
            Categoria categoria = new Categoria(1L, "Category");

            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));

            CategoriaResponse response = new CategoriaResponse(1L, "Category");

            try (MockedStatic<CategoriaMapper> mocked = mockStatic(CategoriaMapper.class)) {
                service.buscarPorId(1L);

                mocked.when(() -> CategoriaMapper.toDTO(categoria)).thenReturn(response);

                mocked.verify(() -> CategoriaMapper.toDTO(categoria));
                verify(categoriaRepository, times(1)).findById(1L);
            }
        }

        @Test
        void buscarPorId_invalido() {
            when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

            IdNotFoundException ex = assertThrows(IdNotFoundException.class, () -> service.buscarPorId(99L));

            assertEquals("ID não encontrado", ex.getMessage());
            verify(categoriaRepository, times(1)).findById(99L);
        }
    }

    @Nested
    class AdicionarCategoria {

        @Test
        void adicionar_categoria() {
            CategoriaRequest categoria = new CategoriaRequest("Category");

            Categoria categoria1 = new Categoria(1L, "Category");

            CategoriaResponse resposta = new CategoriaResponse(1L, "Category");

            try (MockedStatic<CategoriaMapper> mocked = mockStatic(CategoriaMapper.class)) {

                mocked.when(() -> CategoriaMapper.toEntity(categoria)).thenReturn(categoria1);

                when(categoriaRepository.save(categoria1)).thenReturn(categoria1);

                mocked.when(() -> CategoriaMapper.toDTO(categoria1)).thenReturn(resposta);

                CategoriaResponse response = service.adicionarCategoria(categoria);

                assertEquals(resposta, response);

                mocked.verify(() -> CategoriaMapper.toEntity(categoria));
                mocked.verify(() -> CategoriaMapper.toDTO(categoria1));
                verify(categoriaRepository, times(1)).save(categoria1);
            }
        }

    }

    @Nested
    class AtualizarPorId {

        @Test
        void atualizar_por_id_valido() {
            Categoria categoria = new Categoria(1L, "cavalo");

            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));

            CategoriaRequest request = new CategoriaRequest("Cavaleiro");

            CategoriaResponse resposta = new CategoriaResponse(1L, "Cavaleiro");

            try (MockedStatic<CategoriaMapper> mocked = mockStatic(CategoriaMapper.class)) {

                when(categoriaRepository.save(categoria)).thenReturn(categoria);

                mocked.when(() -> CategoriaMapper.toDTO(categoria)).thenReturn(resposta);

                CategoriaResponse response = service.atualizarPorId(1L, request);

                assertEquals(resposta, response);

                mocked.verify(() -> CategoriaMapper.toDTO(categoria));
                verify(categoriaRepository, times(1)).findById(1L);
                verify(categoriaRepository, times(1)).save(categoria);
            }
        }

        @Test
        void atualizar_por_id_invalido() {
            CategoriaRequest request = new CategoriaRequest("Cavaleiro");

            when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

            IdNotFoundException ex = assertThrows(IdNotFoundException.class, () -> service.atualizarPorId(99L, request));

            assertEquals("ID não encontrado", ex.getMessage());
            verify(categoriaRepository, times(1)).findById(99L);
        }

    }

    @Nested
    class DeletarPorId {

        @Test
        void deletar_por_id_valido() {

            Categoria categoria = new Categoria(1L, "category");

            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));

            when(produtoRepository.existsByCategoriaId(1L)).thenReturn(false);

            service.deletarPorId(1L);

            ArgumentCaptor<Categoria> captor = ArgumentCaptor.forClass(Categoria.class);

            verify(categoriaRepository).delete(captor.capture());

            Categoria value = captor.getValue();

            assertEquals(categoria, value);
            assertEquals(1L, value.getId());
            assertEquals("category", value.getNome());
            verify(categoriaRepository, times(1)).findById(1L);
            verify(produtoRepository, times(1)).existsByCategoriaId(1L);
        }

        @Test
        void deletar_por_id_invalido() {
            when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.deletarPorId(99L));

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(categoriaRepository, times(1)).findById(99L);
        }

        @Test
        void deletar_por_id_exists_by_categoria_id() {
            Categoria categoria = new Categoria(1L, "Cadete");

            when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
            when(produtoRepository.existsByCategoriaId(1L)).thenReturn(true);

            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.deletarPorId(1L));

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(categoriaRepository).findById(1L);
            verify(produtoRepository).existsByCategoriaId(1L);
        }

    }

}
