package ecom.merce.ecommerce.service;

import ecom.merce.ecommerce.domain.repository.CategoriaRepository;
import ecom.merce.ecommerce.domain.repository.ProdutoRepository;
import ecom.merce.ecommerce.domain.service.CategoriaService;
import ecom.merce.ecommerce.dto.request.CategoriaRequest;
import ecom.merce.ecommerce.dto.response.CategoriaResponse;
import ecom.merce.ecommerce.entity.Categoria;
import ecom.merce.ecommerce.mapper.CategoriaMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private ProdutoRepository produtoRepository;

    @InjectMocks
    private CategoriaService service;

    @Test
    void buscarPorId() {
        Categoria categoria = new Categoria(1L, "Category");

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));

        CategoriaResponse response = new CategoriaResponse(1L, "Category");

        try(MockedStatic<CategoriaMapper> mocked = mockStatic(CategoriaMapper.class)) {
            service.buscarPorId(1L);

            mocked.when(() -> CategoriaMapper.toDTO(categoria)).thenReturn(response);

            mocked.verify(() -> CategoriaMapper.toDTO(categoria));
            verify(categoriaRepository, times(1)).findById(1L);
        }
    }

    @Test
    void adicionar_categoria() {
        CategoriaRequest categoria = new CategoriaRequest("Category");

        Categoria categoria1 = new Categoria( 1L, "Category");

        CategoriaResponse resposta = new CategoriaResponse(1L, "Category");

        try(MockedStatic<CategoriaMapper> mocked = mockStatic(CategoriaMapper.class)) {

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

    @Test
    void atualizar_por_id() {
        Categoria categoria = new Categoria(1L, "cavalo");

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));

        CategoriaRequest request = new CategoriaRequest("Cavaleiro");

        CategoriaResponse resposta = new CategoriaResponse(1L,"Cavaleiro");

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

}
