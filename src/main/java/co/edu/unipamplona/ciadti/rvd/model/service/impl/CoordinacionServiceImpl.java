/**
 * Aplicación: rvd
 * Archivo: CoordinacionServiceImpl.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.controller
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 10/06/2026
 * Modificaciones:
 * 10/06/2026 - Sebastian Jaimes - Creación inicial
 * 18/08/2026 - Andrés Hernández - Implementación de historial de estados en la carga docente
 * 25/08/2026 - Andrés Hernández - Avalar inscripción de la precarga
 * 25/08/2026 - Andrés Hernández - Rechazo de carga por parte de decano
 * 25/08/2026 - Sebastian Jaimes - Listado coordinaciones por JWT (Coordinador/Decano)
 * 25/08/2026 - Sebastian Jaimes - registradoPor con idPersona, acción e IP
 * 27/08/2026 - Andrés Hernández - Consulta de observaciones en la precarga
 * 27/08/2026 - Andrés Hernández - Unificación en el rechazo de carga
 * 27/08/2026 - Horas de actividades por carga
 * 28/08/2026 - Andrés Hernández - Marcar observaciones como vistas
 * 03/09/2026 - Andrés Hernández - Consulta de solicitudes CDP (Desarrollo académico)
 * 04/09/2026 - Docentes once meses heredados con estado pendiente
 * 07/09/2026 - Sebastian Jaimes - Listado coordinaciones académicas hijas
 * 07/09/2026 - Sebastian Jaimes - Coordinaciones con carga y docentes a verificar
 * 07/09/2026 - Sebastian Jaimes - Listado docentes por periodo, convocatoria y coordinación
 * 07/09/2026 - Sebastian Jaimes - Pendientes de verificación para header
 * 08/09/2026 - Andrés Hernández - Desaprobación de docentes en el preregistro
 * 08/09/2026 - Andrés Hernández - Aprobación de docentes verificados
 * 09/09/2026 - Andrés Hernández - Consulta de CDP para roles académicos
 * 10/09/2026 - Sebastian Jaimes - Coordinaciones contratación (preasignación + Aval Desarrollo)
 * 10/09/2026 - Sebastian Jaimes - Docentes aprobados para contratación
 * 11/09/2026 - Andrés Hernández - Consulta de novedades de actualización
 * 16/09/2026 - Andrés Hernández - Método que devuelve la lista de profesores para la sección de novedades
 * 16/09/2026 - Andrés Hernández - Consulta de los docentes para la sección de novedades
 * 17/09/2026 - Sebastian Jaimes - Valor de contrato con rango de fechas inclusivo
 * 17/09/2026 - Andrés Hernández - Consulta de detalles de actividades para novedades
 * 18/09/2026 - Sebastian Jaimes - Contrato cátedra con horas de actividades
 * 18/09/2026 - Sebastian Jaimes - Salario cátedra como PSM mensual
 * 18/09/2026 - Sebastian Jaimes - CARG_VALOR y autorizado en preasignación
 * 21/09/2026 - Listado desarrollo: Aprobado Decano o Aval con novedad
 * 28/09/2026 - Andrés Hernández - Novedad agregar docente
 * 29/09/2026 - Resumen de horas y centros con ResumenCargaAssembler
 * 30/09/2026 - Andrés Hernández - No tomar en cuenta docentes agregados como novedad para la preasignación
 * 07/10/2026 - Andrés Hernández - Manejo de docentes efectivos para las novedades y la contratación
 * 07/10/2026 - Andrés Hernández - Desasociar un proyecto en la preasignación borra su relacionCargaProyecto
 * 07/10/2026 - Andrés Hernández - Información del docente para contratación
 * 08/10/2026 - Sebastian Jaimes - Información del docente con actividades PTD
 * 13/10/2026 - Andrés Hernández - Consulta de las actividades para mostrar en el PTD
 * 15/10/2026 - Andrés Hernández - Las novedades ahora se relacionan a la modalidad de contratación
 * 21/10/2026 - Andrés Hernández - Busqueda de coordinaciones de contratación permiten revisión por Talento Humano
 * 23/10/2026 - Andrés Hernández - Vice academica ahora consulta solicitudes en 'VICERRECTORIA ACADEMICA' y 'CDP APROBADO'.
 * La información del CDP es del primer registro que encuentre con ese numero
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import co.edu.unipamplona.ciadti.rvd.model.service.ConvocatoriaEstadoService;
import co.edu.unipamplona.ciadti.rvd.model.service.CargaBudgetService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import co.edu.unipamplona.ciadti.rvd.config.security.AuthUserDetails;
import co.edu.unipamplona.ciadti.rvd.config.security.SecurityUtils;
import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.ActividadModalidadMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.CargaDocenteMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.CategoriaCatedraticoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.CoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.DetalleCargaDocenteMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.DocenteCoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.DocenteEfectivoCoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.DocentePlantaCoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.DocentePreasignacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.FechasConvocatoriaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.GrupoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.HorasActividadesCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.InformacionDocenteContratacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.MateriaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.NovedadMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.ObservacionesCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.ProgramaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.ProyectoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.RelacionCargaProyectoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.RestriccionPorCoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.SolicitudCdpMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TipoActividadCriterioMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TipoActividadMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TotalPreasignacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.UnidadMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.PublicHiringRecordMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicHiringRecordDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadHorasResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadModalidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadPtdDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaBudgetOverlay;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocenteFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocentePlantaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DetalleCargaDocenteActividadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DetalleCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DetalleCargaDocenteFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DetalleCargaDocenteItemDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RelacionCargaProyectoListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CategoriaCatedraticoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionBusquedaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteEfectivoCoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.InformacionDocenteContratacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteVerificacionPendienteListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionRestriccionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionRestriccionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DetalleActividadPtdDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocentePlantaCoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocentePreasignacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.FechaModalidadFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.GrupoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.HorasActividadPadreDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.HorasActividadesCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.NovedadListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ObservacionCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ObservacionDecanoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProgramaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProyectoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RelacionCargaProyectoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RelacionConvocatoriaCoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenSolicitudCdpDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionProgramaHorasDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoActividadCriterioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoActividadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalHorasPreasignacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalPreasignacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.UnidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValorContratacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValorPuntosPrecargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ObservacionCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CdpContextDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EnvioVerificacionDetalleCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.HistorialCargaDocenteObservacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.RestriccionCargaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.ConvocatoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.DetalleCargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EscalafonEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.FechasConvocatoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.HistorialCargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.NovedadEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.ObservacionCargaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PeriodoUniversidadEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PuntosCategoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PuntosVigenciaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.RelacionCargaProyectoEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.RestriccionPorCoordinacionEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.NovedadCargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.NovedadCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.AsignarCentroCostoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.AsociacionCoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CategoriaCatedraticoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DetalleCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EscalafonRepository;
import co.edu.unipamplona.ciadti.rvd.model.entity.DocentesPlantaCoordinacionEntityId;
import co.edu.unipamplona.ciadti.rvd.model.repository.DocentesPlantaCoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TrabajadorLaborRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadoCargaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.FechasConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.GrupoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.HistorialCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.MateriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ModalidadContratacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.NovedadRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ObservacionCargaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PersonaProyectoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PersonaGeneralRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ProgramaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PuntosCategoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PuntosVigenciaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.RelacionCargaProyectoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.RestriccionCargaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.RestriccionPorCoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoActividadesRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.UnidadRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.ActividadModalidadProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CoordinacionListadoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DetalleCargaDocenteListadoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DocenteCargaCoordinacionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DocenteEfectivoCoordinacionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.HorasProgramaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.MateriaListadoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.ResumenSolicitudCdpProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.FechaModalidadProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CdpContextProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.HistorialCargaDocenteObservacionProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.CoordinacionService;
import co.edu.unipamplona.ciadti.rvd.model.repository.ConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.util.FechasConvocatoriaCalculator;
import co.edu.unipamplona.ciadti.rvd.util.OnceMesesReporteFilter;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;
import co.edu.unipamplona.ciadti.rvd.util.ResumenCargaAssembler;
import co.edu.unipamplona.ciadti.rvd.util.ValorContratacionCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CoordinacionServiceImpl implements CoordinacionService {

    private static final String ESTADO_CARGA_INICIAL = "REGISTRADO"; // POR DEFINIR
    private static final String ESTADO_CARGA_INSCRITA = "INSCRITO";
    private static final String ESTADO_CARGA_APROBADO_DECANO = "APROBADO DECANO";
    private static final String ESTADO_CARGA_AVAL_DESARROLLO = "AVAL DESARROLLO";
    private static final String ROL_COORDINADOR = "Coordinador";
    private static final String ROL_DECANO = "Decano";
    private static final String ROL_DESARROLLO = "Desarrollo academico";
    private static final String ROL_VICERRECTORIA = "Vicerrectoria academica";
    private static final String ROL_TALENTO = "Talento humano";

    private static final int ESCALA_MONETARIA = 2;
    private static final BigDecimal PUNTOS_DOCENTE_DEFAULT = new BigDecimal("100");
    private static final String PREASIGNACION_SOLO_LECTURA = "La convocatoria tiene restricción activa y esta coordinación no está habilitada para edición en las fechas permitidas.";
    private static final Set<String> CODIGOS_CENTRO_COSTO_ESPECIAL = Set.of("CTEI", "ISU");
    private static final String MENSAJE_PLANTA_SIN_PROYECTO_CTEI_ISU = "Debe tener un proyecto CTEI o ISU asociado para aprobar";
   
    private final CoordinacionRepository coordinacionRepository;
    private final CargaRepository cargaRepository;
    private final ConvocatoriaRepository convocatoriaRepository;
    private final EstadoCargaRepository estadoCargaRepository;
    private final DocentesPlantaCoordinacionRepository docentesPlantaCoordinacionRepository;
    private final TrabajadorLaborRepository trabajadorLaborRepository;
    private final PersonaGeneralRepository personaGeneralRepository;
    private final FechasConvocatoriaRepository fechasConvocatoriaRepository;
    private final PuntosVigenciaRepository puntosVigenciaRepository;
    private final PuntosCategoriaRepository puntosCategoriaRepository;
    private final CategoriaCatedraticoRepository categoriaCatedraticoRepository;
    private final EscalafonRepository escalafonRepository;
    private final CoordinacionMapper coordinacionMapper;
    private final SolicitudCdpMapper solicitudCdpMapper;
    private final NovedadMapper novedadMapper;
    private final DocentePlantaCoordinacionMapper docentePlantaCoordinacionMapper;
    private final DocentePreasignacionMapper docentePreasignacionMapper;
    private final FechasConvocatoriaMapper fechasConvocatoriaMapper;
    private final CategoriaCatedraticoMapper categoriaCatedraticoMapper;
    private final CargaDocenteRepository cargaDocenteRepository;
    private final NovedadCargaDocenteRepository novedadCargaDocenteRepository;
    private final HistorialCargaDocenteRepository historialCargaDocenteRepository;
    private final ObservacionCargaRepository observacionCargaRepository;
    private final CargaDocenteMapper cargaDocenteMapper;
    private final DocenteCoordinacionMapper docenteCoordinacionMapper;
    private final DocenteEfectivoCoordinacionMapper docenteEfectivoCoordinacionMapper;
    private final InformacionDocenteContratacionMapper informacionDocenteContratacionMapper;
    private final PublicHiringRecordMapper publicHiringRecordMapper;
    private final UnidadRepository unidadRepository;
    private final ProgramaRepository programaRepository;
    private final UnidadMapper unidadMapper;
    private final ProgramaMapper programaMapper;
    private final TipoActividadesRepository tipoActividadesRepository;
    private final TipoActividadCriterioMapper tipoActividadCriterioMapper;
    private final TipoActividadMapper tipoActividadMapper;
    private final RestriccionCargaRepository restriccionCargaRepository;
    private final ObjectMapper objectMapper;
    private final ActividadModalidadMapper actividadModalidadMapper;
    private final MateriaRepository materiaRepository;
    private final ModalidadContratacionRepository modalidadContratacionRepository;
    private final MateriaMapper materiaMapper;
    private final AsociacionCoordinacionRepository asociacionCoordinacionRepository;
    private final AsignarCentroCostoRepository asignarCentroCostoRepository;
    private final GrupoRepository grupoRepository;
    private final GrupoMapper grupoMapper;
    private final PersonaProyectoRepository personaProyectoRepository;
    private final ProyectoMapper proyectoMapper;
    private final DetalleCargaDocenteRepository detalleCargaDocenteRepository;
    private final RelacionCargaProyectoRepository relacionCargaProyectoRepository;
    private final DetalleCargaDocenteMapper detalleCargaDocenteMapper;
    private final RelacionCargaProyectoMapper relacionCargaProyectoMapper;
    private final RestriccionPorCoordinacionRepository restriccionPorCoordinacionRepository;
    private final NovedadRepository novedadRepository;
    private final RestriccionPorCoordinacionMapper restriccionPorCoordinacionMapper;
    private final TotalPreasignacionMapper totalPreasignacionMapper;
    private final HorasActividadesCargaMapper horasActividadesCargaMapper;
    private final ObservacionesCargaMapper observacionesCargaMapper;
    private final ConvocatoriaEstadoService convocatoriaEstadoService;
    private final CargaBudgetService cargaBudgetService;

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionDTO> findCoordinationsByIdConvocatoria(
            Long idConvocatoria,
            Long idPeriodoUniversidad) {
        AuthUserDetails user = requireListadoUser();
        Long idPersona = user.getIdPersonaGeneral();
        boolean coordinador = hasRole(user, ROL_COORDINADOR);
        boolean decano = hasRole(user, ROL_DECANO);
        boolean desarrollo = hasRole(user, ROL_DESARROLLO);
        log.debug(
                "findCoordinationsByIdConvocatoria ===> Listando coordinaciones. idConvocatoria={}, idPeriodoUniversidad={}, idPersona={}, coordinador={}, decano={}, desarrollo={}",
                idConvocatoria,
                idPeriodoUniversidad,
                idPersona,
                coordinador,
                decano,
                desarrollo
        );

        validateListadoFiltros(idConvocatoria, idPeriodoUniversidad);
        List<CoordinacionListadoProjection> projections = new ArrayList<>();
        if (coordinador) {
            projections.addAll(listForCoordinador(
                    idConvocatoria, idPeriodoUniversidad, idPersona));
        }
        if (decano) {
            projections.addAll(listForDecano(
                    idConvocatoria, idPeriodoUniversidad, idPersona));
        }
        if (desarrollo) {
            projections.addAll(listForDesarrollo(
                    idConvocatoria, idPeriodoUniversidad));
        }

        List<CoordinacionDTO> result = coordinacionMapper.toDtoList(projections);
        log.info(
                "findCoordinationsByIdConvocatoria ===> Coordinaciones listadas. idConvocatoria={}, idPeriodoUniversidad={}, total={}",
                idConvocatoria, idPeriodoUniversidad, result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionDTO> findHiringCoordinations(
            Long idConvocatoria,
            Long idPeriodoUniversidad) {
        AuthUserDetails user = requireListadoUser();

        boolean coordinador = hasRole(user, ROL_COORDINADOR);
        boolean talento = hasRole(user, ROL_TALENTO);
        if (!coordinador && !talento) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "El listado de coordinaciones de contratación requiere rol Coordinador o Talento humano");
        }

        Long idPersona = user.getIdPersonaGeneral();
        log.debug(
                "findHiringCoordinations ===> Listando coordinaciones. idConvocatoria={}, idPeriodoUniversidad={}, idPersona={}",
                idConvocatoria,
                idPeriodoUniversidad,
                idPersona);

        validateListadoFiltros(idConvocatoria, idPeriodoUniversidad);
        if (idConvocatoria != null) {
            validateHiringConvocatoria(idConvocatoria);
        }

        List<CoordinacionListadoProjection> projections;
        // Talento consulta todas las coordinaciones
        if (talento) {
            if (idConvocatoria != null) {
                projections = coordinacionRepository
                    .findAllByConvocatoriaForHiring(idConvocatoria);
            } else {
                projections = coordinacionRepository
                    .findAllByPeriodoForHiring(idPeriodoUniversidad);
            }
        // Coordinador consulta aquellas en donde esta relacionado
        } else {
            if (idConvocatoria != null) {
                projections = coordinacionRepository
                    .findByConvocatoriaForHiringCoordinator(idConvocatoria, idPersona);
            } else {
                projections = coordinacionRepository
                    .findByPeriodoForHiringCoordinator(idPeriodoUniversidad, idPersona);
            }
        }

        List<CoordinacionDTO> result = coordinacionMapper.toDtoList(projections);
        log.info(
                "findHiringCoordinations ===> Coordinaciones listadas. idConvocatoria={}, idPeriodoUniversidad={}, total={}",
                idConvocatoria,
                idPeriodoUniversidad,
                result.size());
        return result;
    }

    private void validateHiringConvocatoria(Long idConvocatoria) {
        ConvocatoriaEntity convocatoria = convocatoriaRepository.findById(idConvocatoria)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Convocatoria no encontrada"));
        if (!"1".equals(convocatoria.getContratacion())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El id debe corresponder a una convocatoria de contratación");
        }
        if (convocatoria.getIdRelacion() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La convocatoria de contratación no está relacionada con una de preasignación");
        }
    }

    private AuthUserDetails requireListadoUser() {
        AuthUserDetails user;
        try {
            user = SecurityUtils.requireUser();
            System.out.println("[DEBUG] USER: " + user);
        } catch (IllegalStateException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
        if (user.getIdPersonaGeneral() == null) {
            throw new ApiException(HttpStatus.FORBIDDEN, "El token no trae idPersona");
        }
        if (!hasRole(user, ROL_COORDINADOR) && !hasRole(user, ROL_DECANO) && !hasRole(user, ROL_DESARROLLO) && !hasRole(user, ROL_VICERRECTORIA) && !hasRole(user, ROL_TALENTO)) {
            throw new ApiException(HttpStatus.FORBIDDEN,"El listado de coordinaciones requiere rol Coordinador, Decano, Desarrollo academico, Vicerrectoria academica o Talento humano");
        }
        return user;
    }

    private void validateListadoFiltros(Long idConvocatoria, Long idPeriodoUniversidad) {
        if (idConvocatoria != null && idPeriodoUniversidad != null) {
            validateConvocatoriaBelongsToPeriod(idConvocatoria, idPeriodoUniversidad);
        }
        if (idConvocatoria == null && idPeriodoUniversidad == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El periodo universitario es obligatorio cuando no se envía convocatoria");
        }
    }

    private List<CoordinacionListadoProjection> listForCoordinador(
            Long idConvocatoria,
            Long idPeriodoUniversidad,
            Long idPersona) {
        if (idConvocatoria != null) {
            System.out.println("[DEBUG] LISTANDO COMO COORDINADOR");
            System.out.println("[DEBUG] idConvocatoria: " + idConvocatoria);
            System.out.println("[DEBUG] idPersona: " + idPersona);
            return coordinacionRepository.findByConvocatoriaWithCarga(idConvocatoria, idPersona);
        }
        System.out.println("[DEBUG] LISTANDO SIN CONVOCATORIA");
        System.out.println("[DEBUG] idPeriodoUniversidad: " + idPeriodoUniversidad);
        System.out.println("[DEBUG] idPersona: " + idPersona);
        return coordinacionRepository.findWithoutCarga(idPersona, idPeriodoUniversidad);
    }

    private List<CoordinacionListadoProjection> listForDecano(
            Long idConvocatoria,
            Long idPeriodoUniversidad,
            Long idPersona) {
        if (idConvocatoria != null) {
            System.out.println("[DEBUG] LISTANDO COMO DECANO");
            System.out.println("[DEBUG] idConvocatoria: " + idConvocatoria);
            System.out.println("[DEBUG] idPersona: " + idPersona);
            return coordinacionRepository.findByConvocatoriaForDean(idConvocatoria, idPersona);
        }
        System.out.println("[DEBUG] LISTANDO COMO DECANO SIN CONVOCATORIA");
        System.out.println("[DEBUG] idPeriodoUniversidad: " + idPeriodoUniversidad);
        System.out.println("[DEBUG] idPersona: " + idPersona);
        return coordinacionRepository.findByPeriodoForDean(idPeriodoUniversidad, idPersona);
    }

    private List<CoordinacionListadoProjection> listForDesarrollo(
            Long idConvocatoria,
            Long idPeriodoUniversidad) {

        if (idConvocatoria != null) {
            log.debug(
                    "listForDesarrollo ===> Listando cargas APROBADO DECANO o AVAL DESARROLLO con novedad. idConvocatoria={}",
                    idConvocatoria
            );

            return coordinacionRepository
                    .findByConvocatoriaForDevelopment(idConvocatoria);
        }

        log.debug(
                "listForDesarrollo ===> Listando cargas APROBADO DECANO o AVAL DESARROLLO con novedad por periodo. idPeriodoUniversidad={}",
                idPeriodoUniversidad
        );

        return coordinacionRepository
                .findByPeriodoForDevelopment(idPeriodoUniversidad);
    }

    private static boolean hasRole(AuthUserDetails user, String role) {
        return user.getRoles().stream()
                .filter(Objects::nonNull)
                .anyMatch(item -> role.equalsIgnoreCase(item.trim()));
    }

    private void validateConvocatoriaBelongsToPeriod(
            Long idConvocatoria,
            Long idPeriodoUniversidad) {
        var periodo = convocatoriaRepository.findPeriodoEntityByConvocatoriaId(idConvocatoria);
        if (periodo == null || !Objects.equals(periodo.getId(), idPeriodoUniversidad)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria no pertenece al periodo universitario indicado");
        }
    }

    @Override
    @Transactional
    public void savePreload(
            RelacionConvocatoriaCoordinacionDTO dto) {

        log.info(
                "savePreload ===> Guardando preasignación. idCoordinacion={}, idConvocatoria={}",
                dto != null
                        ? dto.idCoordinacion()
                        : null,
                dto != null
                        ? dto.idConvocatoria()
                        : null
        );

        validateSavePreload(dto);

        ConvocatoriaEntity convocatoriaDestino =
                convocatoriaRepository
                        .findById(
                                dto.idConvocatoria()
                        )
                        .orElseThrow(() ->
                                new ApiException(
                                        HttpStatus.NOT_FOUND,
                                        "Convocatoria no encontrada"
                                )
                        );

        Optional<CargaEntity> cargaExistente =
                cargaRepository
                        .findFirstByCoordinacionAndPeriodo(
                                dto.idCoordinacion(),
                                convocatoriaDestino
                                        .getIdPeriodoUniversidad()
                        );

        boolean isNewCarga =
                cargaExistente.isEmpty();

        CargaEntity carga =
                cargaExistente.orElseGet(
                        CargaEntity::new
                );

        carga.setIdCoordinacion(
                dto.idCoordinacion()
        );

        carga.setIdConvocatoria(
                dto.idConvocatoria()
        );

        if (carga.getIdEstadoCarga() == null) {
            carga.setIdEstadoCarga(
                    resolveEstadoCargaInicialId()
            );
        }

        carga.setRegistradoPor(
                RegistradoPorUtils.value(
                        isNewCarga
                                ? Accion.INSERT
                                : Accion.UPDATE
                )
        );

        carga.setFechaCambio(
                new Date()
        );

        cargaRepository.save(carga);

        log.info(
                "savePreload ===> Preasignación guardada. idCarga={}, idCoordinacion={}, idConvocatoria={}",
                carga.getId(),
                dto.idCoordinacion(),
                dto.idConvocatoria()
        );

        if (isNewCarga) {
            inheritOnceMesesTeachers(carga);
        }
    }

    private void inheritOnceMesesTeachers(CargaEntity cargaDestino) {

        if (cargaDestino == null
                || cargaDestino.getId() == null
                || cargaDestino.getIdConvocatoria() == null
                || cargaDestino.getIdCoordinacion() == null) {
            return;
        }

        ConvocatoriaEntity convocatoriaDestino =
                convocatoriaRepository
                        .findById(cargaDestino.getIdConvocatoria())
                        .orElse(null);

        if (convocatoriaDestino == null
                || convocatoriaDestino.getIdRelacion() == null) {

            log.debug(
                    "inheritOnceMesesTeachers ===> "
                            + "Sin relación de convocatoria. idCarga={}",
                    cargaDestino.getId()
            );

            return;
        }

        Optional<CargaEntity> cargaOrigenOpt =
                cargaRepository
                        .findFirstByIdCoordinacionAndIdConvocatoria(
                                cargaDestino.getIdCoordinacion(),
                                convocatoriaDestino.getIdRelacion()
                        );

        if (cargaOrigenOpt.isEmpty()) {

            log.debug(
                    "inheritOnceMesesTeachers ===> "
                            + "No hay carga origen. "
                            + "idCoordinacion={}, idConvocatoriaRelacion={}",
                    cargaDestino.getIdCoordinacion(),
                    convocatoriaDestino.getIdRelacion()
            );

            return;
        }

        Long idCargaOrigen = cargaOrigenOpt.get().getId();

        List<CargaDocenteEntity> docentesOrigen =
                cargaDocenteRepository.findByIdCarga(idCargaOrigen);

        if (docentesOrigen.isEmpty()) {

            log.debug(
                    "inheritOnceMesesTeachers ===> "
                            + "Sin docentes en origen. idCargaOrigen={}",
                    idCargaOrigen
            );

            return;
        }

        Map<Long, NovedadCargaDocenteEntity> ultimaAprobadaPorDocente =
                new LinkedHashMap<>();

        List<NovedadCargaDocenteEntity> novedadesAprobadas =
                novedadCargaDocenteRepository
                        .findLastApprovedByCarga(idCargaOrigen);

        for (NovedadCargaDocenteEntity novedad : novedadesAprobadas) {

            ultimaAprobadaPorDocente.put(
                    novedad.getIdCargaDocente(),
                    novedad
            );
        }

        int heredados = 0;

        for (CargaDocenteEntity origen : docentesOrigen) {

            NovedadCargaDocenteEntity aprobada =
                    ultimaAprobadaPorDocente.get(origen.getId());

            Optional<CargaDocenteEntity> efectivoOpt =
                    OnceMesesInheritanceResolver.resolve(
                            origen,
                            aprobada
                    );

            if (efectivoOpt.isEmpty()) {
                continue;
            }

            CargaDocenteEntity efectivo = efectivoOpt.get();

            if (efectivo.getIdPersonaGeneral() != null
                    && cargaDocenteRepository
                            .existsByIdPersonaGeneralAndIdCargaAndIdModalidadContratacion(
                                    efectivo.getIdPersonaGeneral(),
                                    cargaDestino.getId(),
                                    efectivo.getIdModalidadContratacion()
                            )) {

                continue;
            }

            FechasConvocatoriaEntity fechaDestino =
                    fechasConvocatoriaRepository
                            .findByConvocatoriaAndModalidad(
                                    cargaDestino.getIdConvocatoria(),
                                    efectivo.getIdModalidadContratacion()
                            )
                            .orElseThrow(() -> new ApiException(
                                    HttpStatus.NOT_FOUND,
                                    "No existe fecha de convocatoria "
                                            + "en la convocatoria destino"
                                            + " para la modalidad "
                                            + efectivo.getIdModalidadContratacion()
                            ));

            CargaDocenteEntity copia =
                    cloneCargaDocenteForInheritance(
                            efectivo,
                            cargaDestino.getId(),
                            fechaDestino
                    );

            cargaDocenteRepository.save(copia);

            heredados++;
        }

        log.info(
                "inheritOnceMesesTeachers ===> "
                        + "Docentes once meses heredados. "
                        + "idCargaDestino={}, total={}",
                cargaDestino.getId(),
                heredados
        );
    }

    private CargaDocenteEntity cloneCargaDocenteForInheritance(
            CargaDocenteEntity origen,
            Long idCargaDestino,
            FechasConvocatoriaEntity fechaDestino) {

        CargaDocenteEntity copia = new CargaDocenteEntity();

        copia.setIdCarga(idCargaDestino);
        copia.setIdPersonaGeneral(
                origen.getIdPersonaGeneral()
        );
        copia.setIdModalidadContratacion(
                origen.getIdModalidadContratacion()
        );
        copia.setIdCategoriaCatedratico(
                origen.getIdCategoriaCatedratico()
        );
        copia.setIdFechasConvocatoria(
                fechaDestino.getId()
        );
        copia.setFechaInicio(
                origen.getFechaInicio()
        );

        copia.setFechaFin(
                origen.getFechaFin()
        );
        // copia.setValorContrato(origen.getValorContrato());
        // copia.setValorPrestaciones(origen.getValorPrestaciones());
        // copia.setTotalContrato(origen.getTotalContrato());
        copia.setSalario(
                origen.getSalario()
        );
        copia.setEstado("0");
        copia.setVigente(
                origen.getVigente()
        );
        copia.setHoras(
                origen.getHoras()
        );
        copia.setValorHora(
                origen.getValorHora()
        );
        copia.setPuntos(
                origen.getPuntos()
        );
        copia.setValorPunto(
                origen.getValorPunto()
        );
        copia.setHorasDeExcepcion(
                origen.getHorasDeExcepcion()
        );
        copia.setSemanas(
                origen.getSemanas()
        );
        copia.setNivelFormacion(
                origen.getNivelFormacion()
        );
        copia.setMomento(
                origen.getMomento()
        );
        copia.setOnceMeses(
                origen.getOnceMeses()
        );
        copia.setRegistradoPor(
                RegistradoPorUtils.value(Accion.INSERT)
        );
        copia.setFechaCambio(
                new Date()
        );

        return copia;
    }

    private void validatePreassignmentWriteAllowedByCarga(Long idCarga) {
        if (idCarga == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la carga es obligatorio");
        }

        CargaEntity carga = cargaRepository.findById(idCarga)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga));

        validatePreassignmentWriteAllowed(carga);
    }

    private void validatePreassignmentWriteAllowedByCargaDocente(Long idCargaDocente) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la carga docente es obligatorio");
        }

        CargaDocenteEntity cargaDocente = cargaDocenteRepository.findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente con id " + idCargaDocente));

        validatePreassignmentWriteAllowedByCarga(cargaDocente.getIdCarga());
    }

    private void validatePreassignmentWriteAllowedByDetalle(Long idDetalleCargaDocente) {
        if (idDetalleCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id del detalle de carga docente es obligatorio");
        }

        DetalleCargaDocenteEntity detalle = detalleCargaDocenteRepository.findById(idDetalleCargaDocente)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el detalle de carga docente con id " + idDetalleCargaDocente));

        validatePreassignmentWriteAllowedByCargaDocente(detalle.getIdCargaDocente());
    }

    private void validatePreassignmentWriteAllowed(CargaEntity carga) {
        if (carga == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga de la preasignación");
        }

        if (isPreassignmentWriteAllowed(carga.getIdConvocatoria(), carga.getIdCoordinacion())) {
            return;
        }

        log.warn("validatePreassignmentWriteAllowed ===> Escritura bloqueada. idCarga={}, idConvocatoria={}, idCoordinacion={}",
                carga.getId(), carga.getIdConvocatoria(), carga.getIdCoordinacion());

        throw new ApiException(HttpStatus.FORBIDDEN, PREASIGNACION_SOLO_LECTURA);
    }

    private boolean isPreassignmentWriteAllowed(Long idConvocatoria, Long idCoordinacion) {
        if (idConvocatoria == null || idCoordinacion == null) {
            return false;
        }

        var convocatoria = convocatoriaRepository.findById(idConvocatoria)
                .orElse(null);

        if (convocatoria == null) {
            return false;
        }

        Long totalRestricciones = restriccionPorCoordinacionRepository.countActiveNonExpiredRestrictionsByConvocatoria(idConvocatoria);

        boolean tieneRestriccionesNoVencidas = totalRestricciones != null && totalRestricciones > 0;

        if (!tieneRestriccionesNoVencidas) {
            return "1".equals(convocatoria.getEstado());
        }

        Long totalRestriccionesEditables = restriccionPorCoordinacionRepository
                .countEditableRestrictionsByConvocatoriaAndCoordinacion(
                        idConvocatoria,
                        idCoordinacion);

        return totalRestriccionesEditables != null && totalRestriccionesEditables > 0;
    }

    private void validateAssignablePreloadCall(Long idConvocatoria) {
        if (idConvocatoria == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria es obligatoria");
        }

        var convocatoria = convocatoriaRepository.findById(idConvocatoria)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Convocatoria no encontrada"));

        Long totalRestricciones = restriccionPorCoordinacionRepository
                .countActiveNonExpiredRestrictionsByConvocatoria(idConvocatoria);

        boolean tieneRestriccionesNoVencidas =
                totalRestricciones != null && totalRestricciones > 0;

        if (!"1".equals(convocatoria.getEstado()) || tieneRestriccionesNoVencidas) {
            log.warn("validateAssignablePreloadCall ===> Convocatoria no asignable libremente. idConvocatoria={}, estado={}, restricciones={}",
                    idConvocatoria,
                    convocatoria.getEstado(),
                    totalRestricciones);

            throw new ApiException(HttpStatus.CONFLICT, "La convocatoria no está disponible para asignación libre."
            );
        }
    }


    private Long resolveEstadoCargaInicialId() {
        return estadoCargaRepository.findByNombre(ESTADO_CARGA_INICIAL)
                .map(estado -> estado.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,"No existe el estado de carga inicial: " + ESTADO_CARGA_INICIAL));
    }

    private Long resolveEstadoCargaInscritaId() {
        return estadoCargaRepository.findByNombre(ESTADO_CARGA_INSCRITA)
                .map(estado -> estado.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,"No existe el estado de carga inscrita: " + ESTADO_CARGA_INSCRITA));
    }

    private Long resolveEstadoCargaAprobadoDecanoId() {
        return estadoCargaRepository.findByNombre(ESTADO_CARGA_APROBADO_DECANO)
                .map(estado -> estado.getId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "No existe el estado de carga aprobado decano: "
                                + ESTADO_CARGA_APROBADO_DECANO
                ));
    }

    private Long resolveEstadoCargaAvalDesarrolloId() {
        return estadoCargaRepository.findByNombre(ESTADO_CARGA_AVAL_DESARROLLO)
                .map(estado -> estado.getId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "No existe el estado de carga aval desarrollo: "
                                + ESTADO_CARGA_AVAL_DESARROLLO
                ));
    }

    private void validateSavePreload(RelacionConvocatoriaCoordinacionDTO dto) {
        if (dto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La información de la preasignación es obligatoria"
            );
        }

        if (dto.idCoordinacion() == null || dto.idConvocatoria() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinación y la convocatoria son obligatorias"
            );
        }

        if (!coordinacionRepository.existsById(dto.idCoordinacion())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Coordinación no encontrada");
        }

        if (!convocatoriaRepository.existsById(dto.idConvocatoria())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Convocatoria no encontrada");
        }

        validateAssignablePreloadCall(dto.idConvocatoria());

    }

    @Override
    @Transactional(readOnly = true)
    public List<DocentePlantaCoordinacionDTO> listCareerProfessors(Long idCoordinacion) {
        log.debug("listCareerProfessors ===> Listando docentes de planta. idCoordinacion={}", idCoordinacion);
        
        List<DocentePlantaCoordinacionDTO> result = docentePlantaCoordinacionMapper.toDtoList(docentesPlantaCoordinacionRepository.findByIdCoordinacion(idCoordinacion));
        
        log.info("listCareerProfessors ===> Docentes de planta listados. idCoordinacion={}, total={}",idCoordinacion, result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocentePreasignacionDTO> searchProfessor(
            String nombre,
            String documento,
            Long idModalidadContratacion,
            Long idConvocatoria) {
        log.debug("searchProfessor ===> Buscando docente. nombre={}, documento={}, idModalidad={}, idConvocatoria={}",
                nombre, documento, idModalidadContratacion, idConvocatoria);
        String nombreParam = normalizeParam(nombre);
        String documentoParam = normalizeParam(documento);
        if (nombreParam == null && documentoParam == null) {
            log.debug("searchProfessor ===> Búsqueda de docente sin criterios. Se retorna lista vacía");
            return Collections.emptyList();
        }
        List<DocentePreasignacionDTO> result = docentePreasignacionMapper.toDtoList(
                personaGeneralRepository.searchProfessorsForPreassignment(
                        nombreParam, documentoParam, idModalidadContratacion, idConvocatoria));
                        
        log.info("searchProfessor ===> Docentes encontrados. total={}", result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocentePreasignacionDTO> searchFreeProfessor(
            String nombre,
            String documento,
            Long idModalidadContratacion) {

        log.debug(
                "searchFreeProfessor ===> Buscando docente libre. nombre={}, documento={}, idModalidad={}",
                nombre,
                documento,
                idModalidadContratacion
        );

        String nombreParam = normalizeParam(nombre);
        String documentoParam = normalizeParam(documento);

        if (nombreParam == null && documentoParam == null) {
            return Collections.emptyList();
        }

        List<DocentePreasignacionDTO> result =
                docentePreasignacionMapper.toDtoList(
                        personaGeneralRepository.searchFreeProfessorsForNovelty(
                                nombreParam,
                                documentoParam,
                                idModalidadContratacion
                        )
                );

        log.info(
                "searchFreeProfessor ===> Docentes libres encontrados. total={}",
                result.size()
        );

        return result;
    }

    private String normalizeParam(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FechaModalidadFormularioDTO> getWorkDate(Long idCarga, Long idModalidadContratacion) {
        log.debug("getWorkDate ===> Consultando fechas de trabajo. idCarga={}, idModalidad={}",
                idCarga, idModalidadContratacion);

        if (idCarga == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la carga es obligatorio");
        }
        if (!cargaRepository.existsById(idCarga)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga);
        }

        List<FechaModalidadProjection> fechas =
                fechasConvocatoriaRepository
                        .findByCargaAndModalityAndRestrictionSemanal(
                                idCarga,
                                idModalidadContratacion
                        );

        List<FechaModalidadFormularioDTO> result =
                fechasConvocatoriaMapper.toModalidadDtoList(fechas);

        log.info("getWorkDate ===> Fechas de trabajo consultadas. idCarga={}, total={}",
                idCarga, result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public ValorPuntosPrecargaDTO getValuePointsPreload(Long anio, Long idCategoriaCatedratico, Long idPersonaGeneral, Long idModalidadContratacion) {
        log.debug("getValuePointsPreload ===> Calculando valor puntos precarga. anio={}, idCategoria={}, idPersona={}", anio, idCategoriaCatedratico, idPersonaGeneral);

        PuntosVigenciaEntity vigencia = puntosVigenciaRepository.findByAnio(anio).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"No existe valor de puntos para la vigencia " + anio));

        PuntosCategoriaEntity puntosCategoria = puntosCategoriaRepository.findByIdCategoriaCatedratico(idCategoriaCatedratico);

        BigDecimal valorPunto = parseValor(vigencia.getValorPunto(), "valor del punto de la vigencia");
        BigDecimal puntosCategoriaValor = parseValor(puntosCategoria.getPuntos(), "puntos de la categoria");
        BigDecimal valorHora = valorPunto.multiply(puntosCategoriaValor).setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        BigDecimal valorPuntoEscalado = valorPunto.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        String formaPago = resolveFormaPago(idModalidadContratacion);

        if (idPersonaGeneral == null) {
            log.info(
                    "getValuePointsPreload ===> Valor puntos precarga calculado sin persona. anio={}, valorHora={}, formaPago={}",
                    anio, valorHora, formaPago);
            return new ValorPuntosPrecargaDTO(
                    valorHora, valorPuntoEscalado, null, null, formaPago);
        }

        EscalafonEntity escalafon = escalafonRepository
                .findByIdCategoriaCatedratico(idCategoriaCatedratico, idPersonaGeneral);
        if (escalafon == null) {
            log.warn(
                    "getValuePointsPreload ===> Escalafón no encontrado. idPersona={}, idCategoria={}",
                    idPersonaGeneral, idCategoriaCatedratico);
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe escalafon para la persona.");
        }

        BigDecimal puntosDocente = parseValor(escalafon.getPuntos(), "puntos del docente (escalafon)");
        BigDecimal asignacionSalarial = puntosDocente.multiply(valorPunto)
                .setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);

        log.info(
                "getValuePointsPreload ===> Valor puntos precarga calculado. anio={}, idPersona={}, valorHora={}, formaPago={}",
                anio, idPersonaGeneral, valorHora, formaPago);
        return new ValorPuntosPrecargaDTO(
                valorHora,
                valorPuntoEscalado,
                puntosDocente.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP),
                asignacionSalarial,
                formaPago);
    }

    private String resolveFormaPago(Long idModalidadContratacion) {
        if (idModalidadContratacion == null) {
            return null;
        }
        return restriccionCargaRepository.findById(idModalidadContratacion)
                .map(RestriccionCargaEntity::getFormaPago)
                .orElse(null);
    }

    private BigDecimal parseValor(String valor, String campo) {
        if (!StringUtils.hasText(valor)) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "El " + campo + " no esta definido");
        }
        try {
            return new BigDecimal(valor.trim());
        } catch (NumberFormatException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "El " + campo + " no es un valor numerico valido: " + valor);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaCatedraticoDTO> listProfessorCategory(Long idModalidadContratacion) {
        log.debug("listProfessorCategory ===> Listando categorias catedratico. idModalidad={}", idModalidadContratacion);
        
        List<CategoriaCatedraticoDTO> result = categoriaCatedraticoMapper.toDtoList(categoriaCatedraticoRepository.findAllCategories(idModalidadContratacion));
        
        log.info("listProfessorCategory ===> Categorias catedratico listadas. idModalidad={}, total={}", idModalidadContratacion, result.size());
        return result;
    }

    @Override
    @Transactional
    public void addProfessor(CargaDocenteFormularioDTO dto) {
        log.info("addProfessor ===> Agregando docente. idPersona={}, idCarga={}, idModalidad={}", dto.idPersonaGeneral(), dto.idCarga(), dto.idModalidadContratacion());
        
        validatePreassignmentWriteAllowedByCarga(dto.idCarga());

        if (dto.idPersonaGeneral() != null
                && cargaDocenteRepository.existsByIdPersonaGeneralAndIdCargaAndIdModalidadContratacionAndIdFechasConvocatoria(
                        dto.idPersonaGeneral(), dto.idCarga(), dto.idModalidadContratacion(), dto.fechasConvocatoria().id())) {
            log.warn("addProfessor ===> Docente duplicado en modalidad. idPersona={}, idCarga={}", dto.idPersonaGeneral(), dto.idCarga());
            throw new ApiException(HttpStatus.CONFLICT, "El docente ya se encuentra registrado en esta modalidad de contratacion");
        }
        CargaDocenteEntity entity = cargaDocenteMapper.toEntity(dto);
        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
        entity.setFechaCambio(new Date());
        entity.setEstado("0");
        entity.setVigente("1");
        entity.setOnceMeses(FechasConvocatoriaCalculator.calcularOnceMesesPorSemanas(dto.semanas()));
        applyHorasDeExcepcion(entity);
        applyInclusiveContractValues(entity);
        Long idNewCargaDocente = cargaDocenteRepository.save(entity).getId();

        // Registrar el estado dentro del historial
        registerProfessorPreloadHistory(idNewCargaDocente);
        cargaBudgetService.refreshPreassignmentTotals(dto.idCarga());

        log.info("addProfessor ===> Docente agregado. idCargaDocente={}", entity.getId());
    }

    // Metodo auxiliar que agrega el profesor a la carga si hay presupuesto, devolviendo su ID
    // Solo debe ser usado para la novedad de agregar docente
    @Override
    @Transactional
    public Long auxAddProfessorForNovelty(CargaDocenteFormularioDTO dto, Boolean isDocenteHeredado) {
        log.info("auxAddProfessorForNovelty ===> Agregando docente para novedad. idCarga={}, idModalidad={}", dto.idCarga(), dto.idModalidadContratacion());
        
        validatePreassignmentWriteAllowedByCarga(dto.idCarga());

        if (dto.idPersonaGeneral() != null
                && cargaDocenteRepository.existsByIdPersonaGeneralAndIdCargaAndIdModalidadContratacionAndIdFechasConvocatoria(
                        dto.idPersonaGeneral(), dto.idCarga(), dto.idModalidadContratacion(), dto.fechasConvocatoria().id())) {
            log.warn("auxAddProfessorForNovelty ===> Docente duplicado en modalidad. idPersona={}, idCarga={}", dto.idPersonaGeneral(), dto.idCarga());
            throw new ApiException(HttpStatus.CONFLICT, "El docente ya se encuentra registrado en esta modalidad de contratacion desde la precarga");
        }

        CargaDocenteEntity entity = cargaDocenteMapper.toEntity(dto);
        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
        entity.setFechaCambio(new Date());
        entity.setEstado("4");
        entity.setVigente("1");
        entity.setCreadoEnNovedad("1");
        entity.setOnceMeses(FechasConvocatoriaCalculator.calcularOnceMesesPorSemanas(dto.semanas()));
        applyHorasDeExcepcion(entity);
        applyInclusiveContractValues(entity);

        // Revisar si la comparación es valida
        CargaBudgetOverlay overlay = new CargaBudgetOverlay(
            null,
            entity.getIdModalidadContratacion(),
            entity.getFechaInicio(),
            entity.getFechaFin(),
            entity.getSalario(),
            entity.getValorHora(),
            parseDecimal(entity.getSemanas()),
            parseDecimal(entity.getHoras()),
            entity.getPuntos(),
            entity.getValorPunto(),
            isDocenteHeredado
        );
        cargaBudgetService.assertAdditionNotExceedsAuthorized(dto.idCarga(), overlay);


        // Si el presupuesto lo permite, agregar en la carga docente
        Long idNewCargaDocente = cargaDocenteRepository.save(entity).getId();

        log.info("auxAddProfessorForNovelty ===> Docente agregado para novedad. idCargaDocente={}", idNewCargaDocente);
        return idNewCargaDocente;
    }

    // Para listar a docentes planta se debe hacer de otra manera. Una consulta aparte, no relacionada con idModalidadContratacion.
    @Override
    @Transactional(readOnly = true)
    public List<DocenteCoordinacionDTO> listProfessors(Long idCarga, Long idModalidadContratacion) {
        log.debug("listProfessors ===> Listando docentes. idCarga={}, idModalidad={}",
                idCarga, idModalidadContratacion);

        if (idCarga == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la carga es obligatorio");
        }
        if (!cargaRepository.existsById(idCarga)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga);
        }

        List<DocenteCargaCoordinacionProjection> projections =
                cargaDocenteRepository.findProfessorsByCargaAndModality(
                        idCarga, idModalidadContratacion);
        List<DocenteCoordinacionDTO> result = docenteCoordinacionMapper.toDtoList(projections);
        log.info("listProfessors ===> Docentes listados. idCarga={}, total={}", idCarga, result.size());
        return result;
    }

    // Para listar a docentes planta se debe hacer de otra manera. Una consulta aparte, no relacionada con idModalidadContratacion. Aqui tambien.
    @Override
    @Transactional(readOnly = true)
    public List<DocenteEfectivoCoordinacionDTO> listAlterationProfessors(Long idCarga, Long idModalidadContratacion) {
        log.debug("listAlterationProfessors ===> Listando docentes. idCarga={}, idModalidad={}",
                idCarga, idModalidadContratacion);

        if (idCarga == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la carga es obligatorio");
        }
        if (!cargaRepository.existsById(idCarga)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga);
        }

        List<DocenteEfectivoCoordinacionProjection> projections =
                cargaDocenteRepository.findEffectiveProfessorsByCargaAndModality(
                        idCarga, idModalidadContratacion);
        List<DocenteEfectivoCoordinacionDTO> result = docenteEfectivoCoordinacionMapper.toDtoList(projections);
        log.info("listAlterationProfessors ===> Docentes listados. idCarga={}, total={}", idCarga, result.size());
        return result;
    }

        // Para listar a docentes planta se debe hacer de otra manera. Una consulta aparte, no relacionada con idModalidadContratacion.   
    @Override
    @Transactional(readOnly = true)
    public List<DocenteEfectivoCoordinacionDTO> listApprovedProfessorsForHiring(
            Long idCarga,
            Long idModalidadContratacion) {
        log.debug(
                "listApprovedProfessorsForHiring ===> Listando docentes aprobados. idCarga={}, idModalidad={}",
                idCarga,
                idModalidadContratacion);

        if (idCarga == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la carga es obligatorio");
        }
        if (!cargaRepository.existsById(idCarga)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga);
        }

        List<DocenteEfectivoCoordinacionProjection> projections =
                cargaDocenteRepository.findEffectiveProfessorsByCargaAndModality(
                        idCarga, idModalidadContratacion);
        List<DocenteEfectivoCoordinacionDTO> result = docenteEfectivoCoordinacionMapper.toDtoList(projections);
        log.info(
                "listApprovedProfessorsForHiring ===> Docentes aprobados listados. idCarga={}, total={}",
                idCarga,
                result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public InformacionDocenteContratacionDTO findProfessorInformation(Long idCargaDocente) {
        log.debug(
                "findProfessorInformation ===> Consultando información del docente. idCargaDocente={}",
                idCargaDocente);

        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la carga docente es obligatorio");
        }

        var projection = cargaDocenteRepository
                .findProfessorInformationByCargaDocente(idCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga docente con id " + idCargaDocente));

        List<ActividadHorasResumenDTO> horasActividades =
                listVigenteActivityHours(idCargaDocente);
        InformacionDocenteContratacionDTO result =
                informacionDocenteContratacionMapper.toDto(projection, horasActividades);

        log.info(
                "findProfessorInformation ===> Información del docente consultada. idCargaDocente={}, totalTipos={}",
                idCargaDocente,
                horasActividades.size());
        return result;
    }

    @Override
        @Transactional(readOnly = true)
        public List<PublicHiringRecordDTO>
        findPublicHiringRecords(
                Long idPersonaGeneral) {

        log.debug(
                "findPublicHiringRecords ===> " +
                "Consultando contrataciones del docente. " +
                "idPersonaGeneral={}",
                idPersonaGeneral
        );

        if (idPersonaGeneral == null) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "El id de la persona es obligatorio"
                );
        }

        List<PublicHiringRecordDTO> result =
                publicHiringRecordMapper.toDtoList(
                        cargaDocenteRepository
                                .findPublicHiringRecordsByProfessor(
                                        idPersonaGeneral
                                )
                );

        log.info(
                "findPublicHiringRecords ===> " +
                "Contrataciones públicas consultadas. " +
                "idPersonaGeneral={}, total={}",
                idPersonaGeneral,
                result.size()
        );

        return result;
        }

    @Override
    @Transactional(readOnly = true)
    public List<DocenteCoordinacionDTO> listProfessorsForVerification(
            Long idPeriodoUniversidad,
            Long idConvocatoria,
            Long idCoordinacion) {
        log.debug(
                "listProfessorsForVerification ===> Listando docentes. idPeriodoUniversidad={}, idConvocatoria={}, idCoordinacion={}",
                idPeriodoUniversidad,
                idConvocatoria,
                idCoordinacion
        );

        validateVerificationFilters(
                idPeriodoUniversidad,
                idConvocatoria,
                idCoordinacion
        );

        List<DocenteCargaCoordinacionProjection> projections =
                cargaDocenteRepository.findProfessorsByCoordinationCallAndPeriod(
                        idCoordinacion,
                        idConvocatoria,
                        idPeriodoUniversidad
                );
        List<DocenteCoordinacionDTO> result =
                docenteCoordinacionMapper.toDtoList(projections);
        log.info(
                "listProfessorsForVerification ===> Docentes listados. total={}",
                result.size()
        );
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public DocenteVerificacionPendienteListadoDTO listPendingProfessors() {
        log.debug(
                "listPendingProfessors ===> Listando docentes pendientes de verificación"
        );
        DocenteVerificacionPendienteListadoDTO result =
                docenteCoordinacionMapper.toPendienteListado(
                        cargaDocenteRepository
                                .findPendingProfessorsForVerification()
                );
        log.info(
                "listPendingProfessors ===> Pendientes listados. total={}",
                result.total()
        );
        return result;
    }

    private void validateVerificationFilters(
            Long idPeriodoUniversidad,
            Long idConvocatoria,
            Long idCoordinacion) {
        if (idCoordinacion == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El periodo, la convocatoria y la coordinación son obligatorios"
            );
        }
        validatePeriodAndCall(idPeriodoUniversidad, idConvocatoria);
        if (!coordinacionRepository.existsById(idCoordinacion)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la coordinación con id " + idCoordinacion
            );
        }
    }

    private void applyHorasDeExcepcion(CargaDocenteEntity entity) {
        if (entity == null) {
            return;
        }

        entity.setHorasDeExcepcion(
                resolveHorasDeExcepcion(
                        entity.getIdModalidadContratacion(),
                        entity.getIdPersonaGeneral()
                )
        );
    }

    private String resolveHorasDeExcepcion(Long idModalidadContratacion, Long idPersonaGeneral) {
        if (idModalidadContratacion == null || idPersonaGeneral == null) {
            return null;
        }

        return restriccionCargaRepository.findById(idModalidadContratacion)
                .map(RestriccionCargaEntity::getExcepcion)
                .flatMap(excepcion -> extractHorasDeExcepcion(excepcion, idPersonaGeneral))
                .orElse(null);
    }

    private Optional<String> extractHorasDeExcepcion(
            String excepcion,
            Long idPersonaGeneral) {
        if (!StringUtils.hasText(excepcion)) {
            return Optional.empty();
        }

        try {
            JsonNode root = objectMapper.readTree(excepcion);
            JsonNode personas = root.get("personas");

            if (personas == null || !personas.isArray()) {
                return Optional.empty();
            }

            for (JsonNode persona : personas) {
                if (persona == null || !persona.isObject()) {
                    continue;
                }

                Long idPersona = parseLongNode(persona.get("idPersona"));

                if (idPersona == null) {
                    idPersona = parseLongNode(persona.get("id"));
                }

                if (!idPersonaGeneral.equals(idPersona)) {
                    continue;
                }

                JsonNode maximoHorasNode = persona.get("maximoHoras");

                if (maximoHorasNode != null
                        && StringUtils.hasText(maximoHorasNode.asText())) {
                    return Optional.of(maximoHorasNode.asText().trim());
                }
            }

            return Optional.empty();
        } catch (JsonProcessingException ex) {
            log.warn("extractHorasDeExcepcion ===> No fue posible leer la excepción configurada. value={}",
                    excepcion);
            return Optional.empty();
        }
    }

    private Map<Long, String> resolveMaximosHorasPrograma(
            Long idModalidadContratacion) {
        Map<Long, String> result = new LinkedHashMap<>();
        if (idModalidadContratacion == null) { // PARA PODER CARGAR DOCENTES PLANTA
            return result;
        }

        restriccionCargaRepository.findById(idModalidadContratacion)
                .map(RestriccionCargaEntity::getExcepcion)
                .ifPresent(excepcion -> {
                    try {
                        JsonNode root = objectMapper.readTree(excepcion);
                        JsonNode programas = root.get("programas");
                        if (programas == null || !programas.isArray()) {
                            return;
                        }
                        for (JsonNode programa : programas) {
                            if (programa == null || programa.isNull()) {
                                continue;
                            }

                            Long idPrograma;
                            String maximoHoras = null;

                            if (programa.isObject()) {
                                idPrograma = parseLongNode(
                                        programa.get("idPrograma"));
                                if (idPrograma == null) {
                                    idPrograma = parseLongNode(
                                            programa.get("id"));
                                }
                                JsonNode maximoNode =
                                        programa.get("maximoHoras");
                                if (maximoNode != null
                                        && StringUtils.hasText(
                                                maximoNode.asText())) {
                                    maximoHoras = maximoNode.asText().trim();
                                }
                            } else {
                                idPrograma = parseLongNode(programa);
                            }

                            if (idPrograma != null
                                    && StringUtils.hasText(maximoHoras)) {
                                result.putIfAbsent(idPrograma, maximoHoras);
                            }
                        }
                    } catch (JsonProcessingException ex) {
                        log.warn(
                                "resolveMaximosHorasPrograma ===> No fue posible leer excepciones de programa. idModalidad={}",
                                idModalidadContratacion);
                    }
                });

        return result;
    }

    private Map<Long, BigDecimal> loadHorasAsignadasPorPrograma(
            Long idCargaDocente,
            Long idDetalleExcluido) {
        Map<Long, BigDecimal> result = new LinkedHashMap<>();
        List<HorasProgramaProjection> rows =
                detalleCargaDocenteRepository
                        .findHorasByProgramaAndCargaDocente(
                                idCargaDocente,
                                idDetalleExcluido);
        for (HorasProgramaProjection row : rows) {
            if (row.getIdPrograma() == null) {
                continue;
            }
            result.put(
                    row.getIdPrograma(),
                    row.getTotalHoras() != null
                            ? row.getTotalHoras()
                            : BigDecimal.ZERO);
        }
        return result;
    }

    private void validateProgramHourRestrictionOnSave(
            DetalleCargaDocenteFormularioDTO dto) {
        CargaDocenteEntity cargaDocente = cargaDocenteRepository
                .findById(dto.idCargaDocente())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga docente con id "
                                + dto.idCargaDocente()));

        Map<Long, String> maximos = resolveMaximosHorasPrograma(
                cargaDocente.getIdModalidadContratacion());
        if (maximos.isEmpty()) {
            return;
        }

        Map<Long, BigDecimal> horasNuevas = new LinkedHashMap<>();
        for (DetalleCargaDocenteItemDTO detalle : dto.detalles()) {
            if (detalle.idPrograma() == null || detalle.horas() == null) {
                continue;
            }
            if (!maximos.containsKey(detalle.idPrograma())) {
                continue;
            }
            horasNuevas.merge(
                    detalle.idPrograma(),
                    BigDecimal.valueOf(detalle.horas()),
                    BigDecimal::add);
        }

        if (horasNuevas.isEmpty()) {
            return;
        }

        Map<Long, BigDecimal> horasAsignadas = loadHorasAsignadasPorPrograma(
                dto.idCargaDocente(),
                null);

        for (Map.Entry<Long, BigDecimal> entry : horasNuevas.entrySet()) {
            assertProgramHoursWithinLimit(
                    entry.getKey(),
                    maximos.get(entry.getKey()),
                    horasAsignadas.getOrDefault(
                            entry.getKey(),
                            BigDecimal.ZERO),
                    entry.getValue());
        }
    }

    private void validateProgramHourRestrictionOnUpdate(
            DetalleCargaDocenteDTO dto,
            Long idDetallePersistido) {
        DetalleCargaDocenteActividadDTO actividad = dto.detalles().get(0);
        Long idPrograma = actividad.programa() != null
                ? actividad.programa().id()
                : null;
        if (idPrograma == null || !StringUtils.hasText(actividad.horas())) {
            return;
        }

        CargaDocenteEntity cargaDocente = cargaDocenteRepository
                .findById(dto.idCargaDocente())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga docente con id "
                                + dto.idCargaDocente()));

        Map<Long, String> maximos = resolveMaximosHorasPrograma(
                cargaDocente.getIdModalidadContratacion());
        String maximoHoras = maximos.get(idPrograma);
        if (!StringUtils.hasText(maximoHoras)) {
            return;
        }

        Map<Long, BigDecimal> horasAsignadas = loadHorasAsignadasPorPrograma(
                dto.idCargaDocente(),
                idDetallePersistido);

        assertProgramHoursWithinLimit(
                idPrograma,
                maximoHoras,
                horasAsignadas.getOrDefault(idPrograma, BigDecimal.ZERO),
                parseHorasDetalle(actividad.horas()));
    }

    private void assertProgramHoursWithinLimit(
            Long idPrograma,
            String maximoHoras,
            BigDecimal horasAsignadas,
            BigDecimal horasNuevas) {
        BigDecimal maximo = parseHorasDetalle(maximoHoras);
        BigDecimal total = horasAsignadas.add(horasNuevas);
        if (total.compareTo(maximo) > 0) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Las horas del programa " + idPrograma
                            + " exceden el máximo permitido de "
                            + maximoHoras
                            + " (asignadas: " + horasAsignadas
                            + ", nuevas: " + horasNuevas + ")");
        }
    }

    private Long parseLongNode(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }

        if (node.isNumber()) {
            return node.longValue();
        }

        if (node.isTextual() && StringUtils.hasText(node.asText())) {
            try {
                return Long.valueOf(node.asText().trim());
            } catch (NumberFormatException ex) {
                return null;
            }
        }

        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocenteCoordinacionDTO> listCareerProfessorLoads(Long idCarga) {
        log.debug("listCareerProfessorLoads ===> idCarga={}", idCarga);
        requireCarga(idCarga);
        List<DocenteCoordinacionDTO> result = docenteCoordinacionMapper.toDtoList(
                cargaDocenteRepository.findPlantProfessorsByCarga(idCarga));
        log.info("listCareerProfessorLoads ===> idCarga={}, total={}", idCarga, result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocenteEfectivoCoordinacionDTO> listCareerAlterationProfessors(Long idCarga) {
        log.debug("listCareerAlterationProfessors ===> idCarga={}", idCarga);
        requireCarga(idCarga);
        List<DocenteEfectivoCoordinacionDTO> result = docenteEfectivoCoordinacionMapper.toDtoList(
                cargaDocenteRepository.findEffectivePlantProfessorsByCarga(idCarga));
        log.info("listCareerAlterationProfessors ===> idCarga={}, total={}", idCarga, result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocenteEfectivoCoordinacionDTO> listCareerApprovedProfessorsForHiring(Long idCarga) {
        log.debug("listCareerApprovedProfessorsForHiring ===> idCarga={}", idCarga);
        requireCarga(idCarga);
        List<DocenteEfectivoCoordinacionDTO> result = docenteEfectivoCoordinacionMapper.toDtoList(
                cargaDocenteRepository.findEffectivePlantProfessorsByCarga(idCarga));
        log.info("listCareerApprovedProfessorsForHiring ===> idCarga={}, total={}", idCarga, result.size());
        return result;
    }

    private void requireCarga(Long idCarga) {
        if (idCarga == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la carga es obligatorio");
        }
        if (!cargaRepository.existsById(idCarga)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga);
        }
    }

    @Override
    @Transactional
    public void updateProfessor(Long idCargaDocente, CargaDocenteFormularioDTO dto) {
        log.info("updateProfessor ===> Actualizando docente. idCargaDocente={}", idCargaDocente);
        CargaDocenteEntity entity = cargaDocenteRepository.findById(idCargaDocente).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente con id " + idCargaDocente));
        
        validatePreassignmentWriteAllowedByCarga(entity.getIdCarga());

        cargaDocenteMapper.updateEntity(dto, entity);
        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
        entity.setFechaCambio(new Date());
        entity.setOnceMeses(
                FechasConvocatoriaCalculator.calcularOnceMesesPorSemanas(dto.semanas()));
        applyHorasDeExcepcion(entity);
        applyInclusiveContractValues(entity);
        cargaDocenteRepository.save(entity);
        cargaBudgetService.refreshPreassignmentTotals(entity.getIdCarga());
        log.info("updateProfessor ===> Docente actualizado. idCargaDocente={}", idCargaDocente);
    }

    @Override
    @Transactional
    public void deleteProfessor(Long idCargaDocente) {
        log.info("deleteProfessor ===> Eliminando docente. idCargaDocente={}", idCargaDocente);

        CargaDocenteEntity entity = cargaDocenteRepository.findById(idCargaDocente)
                .orElseThrow(() -> {
                    log.warn("deleteProfessor ===> Carga docente no encontrada al eliminar. id={}", idCargaDocente);
                    return new ApiException(HttpStatus.NOT_FOUND,
                            "No existe la carga docente con id " + idCargaDocente);
                });

        validatePreassignmentWriteAllowedByCarga(entity.getIdCarga());

        String registradoPor = RegistradoPorUtils.value(Accion.DELETE);
        cargaDocenteRepository.deleteByProcedure(idCargaDocente, registradoPor);

        // Eliminar su historial de estados
        List<HistorialCargaDocenteEntity> historialCargaDocente = historialCargaDocenteRepository.findByIdCargaDocente(idCargaDocente);
        for (HistorialCargaDocenteEntity registro : historialCargaDocente) {
            historialCargaDocenteRepository.deleteByProcedure(
                    registro.getId(), registradoPor);
        }
        cargaBudgetService.refreshPreassignmentTotals(entity.getIdCarga());

        log.info("deleteProfessor ===> Docente eliminado. idCargaDocente={}", idCargaDocente);
    }

    @Override
    public void registerProfessorPreloadHistory(
            Long idCargaDocente) {

        registerProfessorPreloadHistory(
                idCargaDocente,
                null
        );
    }

    
    private void registerProfessorPreloadHistory(
            Long idCargaDocente,
            String observacion) {

        registerProfessorPreloadHistory(
                idCargaDocente,
                observacion,
                null
        );
    }

    private void registerProfessorPreloadHistory(
            Long idCargaDocente,
            String observacion,
            String rolDeLaAccion) {

        log.info(
                "registerProfessorPreloadHistory ===> Registrando estado de carga docente. idCargaDocente={}",
                idCargaDocente
        );

        CargaDocenteEntity cargaDocente =
                cargaDocenteRepository
                        .findById(idCargaDocente)
                        .orElseThrow(() -> {
                            log.warn(
                                    "registerProfessorPreloadHistory ===> Carga docente no encontrada. id={}",
                                    idCargaDocente
                            );

                            return new ApiException(
                                    HttpStatus.NOT_FOUND,
                                    "No existe la carga docente con id "
                                            + idCargaDocente
                            );
                        });

        validatePreassignmentWriteAllowedByCargaDocente(
                idCargaDocente
        );

        AuthUserDetails user;

        try {
            user = SecurityUtils.requireUser();
        } catch (IllegalStateException ex) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    ex.getMessage()
            );
        }

        if (user.getIdPersonaGeneral() == null) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "El token no trae idPersona"
            );
        }

        if (rolDeLaAccion != null && !hasRole(user, rolDeLaAccion)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "El usuario no tiene el rol requerido para registrar esta acción"
            );
        }

        String rolPersonaRegistra = rolDeLaAccion != null
                ? rolDeLaAccion
                : resolveHistorialCargaDocenteRol(user);

        Date fechaRegistro = new Date();

        HistorialCargaDocenteEntity historialCargaDocente =
                new HistorialCargaDocenteEntity();

        historialCargaDocente.setIdCargaDocente(
                idCargaDocente
        );

        historialCargaDocente.setEstado(
                cargaDocente.getEstado()
        );

        historialCargaDocente.setIdPersonaGeneralRegistra(
                user.getIdPersonaGeneral()
        );

        historialCargaDocente.setFecha(
                fechaRegistro
        );

        historialCargaDocente.setObservacion(
                normalizeHistorialCargaDocenteObservacion(
                        observacion
                )
        );

        historialCargaDocente.setRolPersonaGeneralRegistra(
                rolPersonaRegistra
        );

        historialCargaDocente.setRegistradoPor(
                RegistradoPorUtils.value(
                        Accion.INSERT
                )
        );

        historialCargaDocente.setFechaCambio(
                fechaRegistro
        );

        historialCargaDocenteRepository.save(
                historialCargaDocente
        );

        log.info(
                "registerProfessorPreloadHistory ===> Estado registrado. idCargaDocente={}, idPersona={}, rol={}, estado={}",
                idCargaDocente,
                user.getIdPersonaGeneral(),
                rolPersonaRegistra,
                cargaDocente.getEstado()
        );
    }

    private String normalizeHistorialCargaDocenteObservacion(
            String observacion) {

        if (!StringUtils.hasText(observacion)) {
            return null;
        }

        String value = observacion.trim();

        if (value.length() > 500) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La observación no puede superar los 500 caracteres"
            );
        }

        return value;
    }



    private String resolveHistorialCargaDocenteRol(
            AuthUserDetails user) {

        if (hasRole(user, ROL_COORDINADOR)) {
            return ROL_COORDINADOR;
        }

        if (hasRole(user, ROL_DECANO)) {
            return ROL_DECANO;
        }

        if (hasRole(user, ROL_DESARROLLO)) {
            return ROL_DESARROLLO;
        }

        return user.getRoles()
                .stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(role -> !role.isEmpty())
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnidadDTO> listRegionalUnits(Long idCoordinacion) {
        log.debug("listRegionalUnits ===> Listando unidades regionales. idCoordinacion={}", idCoordinacion);
        List<UnidadDTO> result = unidadMapper.toDtoList(unidadRepository.findRegionalUnits(idCoordinacion));
        log.info("listRegionalUnits ===> Unidades regionales listadas. idCoordinacion={}, total={}", idCoordinacion, result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgramaDTO> listProgramsByRegionalUnit(Long idCoordinacion, Long idUnidadRegional, Long idNivelEducativo) {
        log.debug("listProgramsByRegionalUnit ===> Listando programas. idCoordinacion={}, idUnidad={}, idNivel={}", idCoordinacion, idUnidadRegional, idNivelEducativo);
        
        List<ProgramaDTO> result;
        
        if (asociacionCoordinacionRepository.existsProgramasByCoordinacion(idCoordinacion)) {
            result = programaMapper.toDtoList(
                    programaRepository.findByCoordinacionUnidadRegionalAndNivelEducativo(
                            idCoordinacion, idUnidadRegional, idNivelEducativo));
        } else {
            result = programaMapper.toDtoList(
                    programaRepository.findByUnidadRegionalAndNivelEducativo(
                            idUnidadRegional, idNivelEducativo));
        }
        log.info("listProgramsByRegionalUnit ===> Programas listados. idCoordinacion={}, total={}", idCoordinacion, result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoActividadCriterioDTO> listCriteria(Long idTipoActividad) {
        log.debug("listCriteria ===> Listando criterios. idTipoActividad={}", idTipoActividad);
        
        List<TipoActividadCriterioDTO> result = tipoActividadCriterioMapper.toDtoList(
                tipoActividadesRepository.findCriteriaByParentId(idTipoActividad));
        
        log.info("listCriteria ===> Criterios listados. idTipoActividad={}, total={}", idTipoActividad, result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoActividadDTO> listActivityTypes() {
        log.debug("listActivityTypes ===> Listando tipos de actividad");
        
        List<TipoActividadDTO> result = tipoActividadMapper.toDtoList(tipoActividadesRepository.findParentActivityTypes());
        
        log.info("listActivityTypes ===> Tipos de actividad listados. total={}", result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActividadPtdDTO> listPtdActivities(Long idCargaDocente) {
        log.debug("listPtdActivities ===> Listando actividades para el PTD");

        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la carga docente es obligatorio");
        }
        
        List<TipoActividadDTO> actividades = tipoActividadMapper.toDtoList(tipoActividadesRepository.findPtdActivityTypes());
        
        Map<Long, DetalleCargaDocenteListadoProjection> unicos =
            uniqueDetalles(detalleCargaDocenteRepository.findVigenteDetailsByIdCargaDocente(idCargaDocente));
        
        List<ActividadPtdDTO> result = toPtdActivitiesDto(actividades, unicos);
        
        log.info("listPtdActivities ===> Tipos de actividades para el PTD listadas. total={}", actividades.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public ActividadModalidadDTO listActivitiesModality(Long idModalidadContratacion) {
        log.debug("listActivitiesModality ===> Listando actividades por modalidad. idModalidad={}", idModalidadContratacion);

        List<ActividadModalidadProjection> projections = restriccionCargaRepository.findActivitiesByModality(idModalidadContratacion);
        ActividadModalidadDTO result = actividadModalidadMapper.toDto(idModalidadContratacion, projections);

        log.info("listActivitiesModality ===> Actividades por modalidad consultadas. idModalidad={}, total={}", idModalidadContratacion, result.tipoActividades().size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MateriaDTO> listSubjects(Long idPrograma, Long idCoordinacion) {
        log.debug("listSubjects ===> Listando materias. idPrograma={}, idCoordinacion={}", idPrograma, idCoordinacion);
        List<MateriaListadoProjection> materias;

        if (asociacionCoordinacionRepository.existsProgramasByCoordinacion(idCoordinacion)) {
            materias = materiaRepository.findPensumExcluyendoTransversales(idPrograma);
        } else if (asociacionCoordinacionRepository.existsMateriasByCoordinacion(idCoordinacion)) {
            materias = materiaRepository.findTransversalesByCoordinacionAndPrograma(idCoordinacion, idPrograma);
        } else {
            materias = materiaRepository.findByPrograma(idPrograma);
        }

        List<MateriaDTO> result = mapMateriasConGrupo(materias);
        log.info("listSubjects ===> Materias listadas. idPrograma={}, total={}", idPrograma, result.size());
        return result;
    }

    private List<MateriaDTO> mapMateriasConGrupo(List<MateriaListadoProjection> projections) {
        if (projections.isEmpty()) {
            return List.of();
        }
        List<String> codigos = projections.stream()
                .map(MateriaListadoProjection::getCodigoMateria)
                .distinct()
                .toList();
        Set<String> codigosConGrupo = new HashSet<>(grupoRepository.findCodigosMateriaConGrupo(codigos));
        return projections.stream()
                .map(p -> materiaMapper.toDto(
                        p, codigosConGrupo.contains(p.getCodigoMateria())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GrupoDTO> listSubjectGroup(String codigoMateria, Long idPeriodoUniversidad) {
        log.debug("listSubjectGroup ===> Listando grupos. codigoMateria={}, idPeriodo={}", codigoMateria, idPeriodoUniversidad);
        
        List<GrupoDTO> result = grupoMapper.toDtoList(grupoRepository.findByCodigoMateriaAndIdPeriodoUniversidad(codigoMateria, idPeriodoUniversidad));
        
        log.info("listSubjectGroup ===> Grupos listados. codigoMateria={}, total={}",codigoMateria, result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProyectoDTO> listProjectsProfessor(
            Long idPersonaGeneral,
            Long idConvocatoria) {

        log.debug(
                "listProjectsProfessor ===> Listando proyectos del docente. idPersona={}, idConvocatoria={}",
                idPersonaGeneral,
                idConvocatoria
        );

        List<ProyectoDTO> result =
                proyectoMapper.toDtoList(
                        personaProyectoRepository
                                .findProyectosByIdPersonaGeneralAndConvocatoria(
                                        idPersonaGeneral,
                                        idConvocatoria
                                )
                );

        log.info(
                "listProjectsProfessor ===> Proyectos del docente listados. idPersona={}, idConvocatoria={}, total={}",
                idPersonaGeneral,
                idConvocatoria,
                result.size()
        );

        return result;
    }

    @Override
    @Transactional
    public void saveDetailProfessorPreload(DetalleCargaDocenteFormularioDTO dto) {
        log.info("saveDetailProfessorPreload ===> Guardando detalle precarga docente. idCargaDocente={}, detalles={}",
                dto.idCargaDocente(),
                dto.detalles() != null ? dto.detalles().size() : 0);

        Long idCoordinacion = resolveIdCoordinacionByCargaDocente(dto.idCargaDocente());
        validateSaveDetailProfessorPreload(dto, idCoordinacion);

        validatePreassignmentWriteAllowedByCargaDocente(dto.idCargaDocente());

        for (DetalleCargaDocenteItemDTO detalle : dto.detalles()) {
            Long idCentroCosto = resolveIdCentroCosto(detalle, idCoordinacion);
            DetalleCargaDocenteEntity entity = detalleCargaDocenteMapper.toEntity(
                    dto.idCargaDocente(), detalle, idCentroCosto);
            entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
            entity.setFechaCambio(new Date());
            DetalleCargaDocenteEntity saved = detalleCargaDocenteRepository.save(entity);
            saveRelacionesCargaProyecto(saved.getId(), detalle.relacionCargaProyecto());
        }
        detalleCargaDocenteRepository.flush();
        refreshCatedraContractValues(dto.idCargaDocente());
        syncPreassignmentTotals(dto.idCargaDocente());
        log.info("saveDetailProfessorPreload ===> Detalle precarga docente guardado. idCargaDocente={}", dto.idCargaDocente());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetalleCargaDocenteDTO> listDetailProfessorPreload(Long idCargaDocente) {
        log.debug("Listando detalle precarga docente. idCargaDocente={}", idCargaDocente);
        if (!cargaDocenteRepository.existsById(idCargaDocente)) {
            log.warn("Carga docente no encontrada. id={}", idCargaDocente);
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente con id " + idCargaDocente);
        }

        List<DetalleCargaDocenteDTO> result = detalleCargaDocenteMapper.toDtoList(
                detalleCargaDocenteRepository.findByIdCargaDocente(idCargaDocente),
                proyectoMapper);
        
        log.info("listDetailProfessorPreload ===> Detalle precarga docente listado. idCargaDocente={}, total={}", idCargaDocente, result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetalleCargaDocenteDTO> listNoveltyDetailProfessorPreload(Long idCargaDocente) {
        log.debug("Listando novedad detalle precarga docente. idCargaDocente={}", idCargaDocente);
        if (!cargaDocenteRepository.existsById(idCargaDocente)) {
            log.warn("Carga docente no encontrada. id={}", idCargaDocente);
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente con id " + idCargaDocente);
        }

        List<DetalleCargaDocenteDTO> result = detalleCargaDocenteMapper.toDtoList(
                detalleCargaDocenteRepository.findVigenteDetailsByIdCargaDocente(idCargaDocente),
                proyectoMapper);
        
        log.info("listNoveltyDetailProfessorPreload ===> Detalle precarga docente listado. idCargaDocente={}, total={}", idCargaDocente, result.size());
        return result;
    }

    @Override
    @Transactional
    public void updateDetailProfessorPreload(DetalleCargaDocenteDTO dto) {
        log.info("updateDetailProfessorPreload ===> Actualizando detalle precarga. idDetalle={}, idCargaDocente={}",
                dto.idDetalleCargaDocente(), dto.idCargaDocente());

        Long idCoordinacion = resolveIdCoordinacionByCargaDocente(dto.idCargaDocente());
        validateUpdateDetailProfessorPreload(dto, idCoordinacion);

        validatePreassignmentWriteAllowedByCargaDocente(dto.idCargaDocente());

        Long idDetalleCargaDocente = dto.idDetalleCargaDocente();
        DetalleCargaDocenteActividadDTO actividad = dto.detalles().get(0);
        DetalleCargaDocenteEntity detallePersistido = detalleCargaDocenteRepository.findById(idDetalleCargaDocente).orElseThrow();
        Long idCentroCosto = resolveIdCentroCostoFromActividad(actividad, idCoordinacion);
        DetalleCargaDocenteEntity entity = detalleCargaDocenteMapper.toEntityFromDto(dto, idCentroCosto);
        entity.setIdTipoActividad(detalleCargaDocenteMapper
                .resolveTipoActividadFromActividad(
                        actividad,
                        detallePersistido.getIdTipoActividad()));
        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
        entity.setFechaCambio(new Date());
        detalleCargaDocenteRepository.save(entity);
        detalleCargaDocenteRepository.flush();

        relacionCargaProyectoRepository.deleteByIdDetalleCargaDocente(
                idDetalleCargaDocente);
        saveRelacionesCargaProyecto(
                idDetalleCargaDocente,
                detalleCargaDocenteMapper.toRelacionesCargaProyecto(
                        actividad.relacionCargaProyecto()));
        refreshCatedraContractValues(dto.idCargaDocente());
        syncPreassignmentTotals(dto.idCargaDocente());
        log.info("updateDetailProfessorPreload ===> Detalle precarga actualizado. idDetalle={}", idDetalleCargaDocente);
    }

    private void validateSaveDetailProfessorPreload(
            DetalleCargaDocenteFormularioDTO dto,
            Long idCoordinacion) {
        if (dto.idCargaDocente() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,"La carga docente es obligatoria");
        }
        if (!cargaDocenteRepository.existsById(dto.idCargaDocente())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente con id " + dto.idCargaDocente());
        }
        for (DetalleCargaDocenteItemDTO detalle : dto.detalles()) {
            validateDetalleItem(detalle, idCoordinacion);
        }
        validateProgramHourRestrictionOnSave(dto);
    }

    private void validateUpdateDetailProfessorPreload(
            DetalleCargaDocenteDTO dto,
            Long idCoordinacion) {
        if (dto.idDetalleCargaDocente() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id del detalle de carga docente es obligatorio");
        }
        if (dto.idCargaDocente() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,  "La carga docente es obligatoria");
        }
        if (dto.detalles() == null || dto.detalles().size() != 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La actualizacion requiere exactamente un detalle");
        }
        if (!cargaDocenteRepository.existsById(dto.idCargaDocente())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente con id " + dto.idCargaDocente());
        }

        DetalleCargaDocenteEntity detallePersistido = detalleCargaDocenteRepository
                .findById(dto.idDetalleCargaDocente())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el detalle de carga docente con id " + dto.idDetalleCargaDocente()));

        if (!detallePersistido.getIdCargaDocente().equals(dto.idCargaDocente())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El detalle no pertenece a la carga docente enviada");
        }

        validateDetalleActividad(
                dto.detalles().get(0),
                detallePersistido.getIdTipoActividad(),
                idCoordinacion);
        validateProgramHourRestrictionOnUpdate(dto, detallePersistido.getId());
    }


    private void validateDetalleActividad(
            DetalleCargaDocenteActividadDTO actividad,
            Long idTipoActividadPersistido,
            Long idCoordinacion) {
        if (actividad.horas() == null || actividad.horas().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Las horas del detalle son obligatorias");
        }
        Long idCentroCostoResuelto = resolveIdCentroCostoFromActividad(
                actividad, idCoordinacion);
        if (idCentroCostoResuelto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El centro de costo del detalle es obligatorio");
        }
        Long tipoActividad = detalleCargaDocenteMapper
                .resolveTipoActividadFromActividad(
                        actividad,
                        idTipoActividadPersistido);
        if (tipoActividad == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El tipo de actividad del detalle es obligatorio");
        }
        if (actividad.relacionCargaProyecto() != null) {
            for (RelacionCargaProyectoListadoDTO relacion
                    : actividad.relacionCargaProyecto()) {
                validateRelacionCargaProyecto(new RelacionCargaProyectoDTO(
                        relacion.idPersonaProyecto(),
                        relacion.idProyecto()));
            }
        }
    }

    private void validateDetalleItem(
            DetalleCargaDocenteItemDTO detalle,
            Long idCoordinacion) {
        if (detalle.horas() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Las horas del detalle son obligatorias");
        }
        Long idCentroCostoResuelto = resolveIdCentroCosto(detalle, idCoordinacion);
        if (idCentroCostoResuelto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El centro de costo del detalle es obligatorio");
        }
        Long tipoActividad = detalle.idTipoActividadHija() != null ? detalle.idTipoActividadHija() : detalle.idTipoActividad();
        if (tipoActividad == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El tipo de actividad del detalle es obligatorio");
        }
        if (detalle.relacionCargaProyecto() != null) {
            for (RelacionCargaProyectoDTO relacion : detalle.relacionCargaProyecto()) {
                validateRelacionCargaProyecto(relacion);
            }
        }
    }

    private Long resolveIdCoordinacionByCargaDocente(Long idCargaDocente) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria");
        }
        CargaDocenteEntity cargaDocente = cargaDocenteRepository.findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No existe la carga docente con id " + idCargaDocente));
        if (cargaDocente.getIdCarga() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "La carga docente no tiene carga asociada");
        }
        CargaEntity carga = cargaRepository.findById(cargaDocente.getIdCarga())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No existe la carga con id " + cargaDocente.getIdCarga()));
        return carga.getIdCoordinacion();
    }

    private Long resolveIdCentroCosto(
            DetalleCargaDocenteItemDTO detalle,
            Long idCoordinacion) {
        Long idCentroEspecial = findIdCentroCostoByCodigoActividadEspecial(
                detalle.codigoTipoActividad());
        if (idCentroEspecial != null) {
            // Prioridad 1: CTEI/ISU desde coordinación con el mismo COOR_CODIGO.
            return idCentroEspecial;
        }
        Long idCentroPrograma = findIdCentroCostoProgramaAsociado(
                idCoordinacion, detalle.idPrograma());
        if (idCentroPrograma != null) {
            // Prioridad 2: centro de costo del programa en ASOCIACIONCOORDINACION.
            return idCentroPrograma;
        }
        if (detalle.materia() != null && detalle.materia().idCentroCosto() != null) {
            // Prioridad 3: centro de costo de la materia (transversales).
            return detalle.materia().idCentroCosto();
        }
        // Prioridad 4: centro de costo enviado en el formulario.
        return detalle.idCentroCosto();
    }

    private Long resolveIdCentroCostoFromActividad(DetalleCargaDocenteActividadDTO actividad, Long idCoordinacion) {
        Long idCentroEspecial = findIdCentroCostoByCodigoActividadEspecial(resolveCodigoTipoActividad(actividad));
        if (idCentroEspecial != null) {
            return idCentroEspecial;
        }
        Long idPrograma = actividad.programa() != null
                ? actividad.programa().id()
                : null;
        Long idCentroPrograma = findIdCentroCostoProgramaAsociado(
                idCoordinacion, idPrograma);
        if (idCentroPrograma != null) {
            return idCentroPrograma;
        }
        // En update no hay materia.idCentroCosto; se usa el del formulario.
        if (actividad.centroCosto() == null) {
            return null;
        }
        return actividad.centroCosto().id();
    }

    private String resolveCodigoTipoActividad(DetalleCargaDocenteActividadDTO actividad) {
        if (actividad.tipoActividadHija() != null) {
            for (TipoActividadDTO hija : actividad.tipoActividadHija()) {
                if (hija != null && StringUtils.hasText(hija.codigo())) {
                    return hija.codigo();
                }
            }
        }
        if (actividad.tipoActividad() != null
                && StringUtils.hasText(actividad.tipoActividad().codigo())) {
            return actividad.tipoActividad().codigo();
        }
        return null;
    }

    private Long findIdCentroCostoByCodigoActividadEspecial(String codigoTipoActividad) {
        if (!StringUtils.hasText(codigoTipoActividad)) {
            return null;
        }
        String codigo = codigoTipoActividad.trim().toUpperCase();
        if (!CODIGOS_CENTRO_COSTO_ESPECIAL.contains(codigo)) {
            return null;
        }
        return asignarCentroCostoRepository
                .findIdCentroCostoByCodigoCoordinacion(codigo)
                .orElse(null);
    }

    private Long findIdCentroCostoProgramaAsociado(Long idCoordinacion, Long idPrograma) {
        if (idCoordinacion == null || idPrograma == null) {
            return null;
        }
        return asociacionCoordinacionRepository
                .findIdCentroCostoByCoordinacionAndPrograma(
                        idCoordinacion, idPrograma)
                .orElse(null);
    }

    private void validateRelacionCargaProyecto(RelacionCargaProyectoDTO relacion) {
        if (relacion.idPersonaProyecto() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La persona proyecto es obligatoria");
        }
        if (relacion.idProyecto() != null && !personaProyectoRepository.existsByIdAndIdProyecto(relacion.idPersonaProyecto(), relacion.idProyecto())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La persona proyecto no corresponde al proyecto indicado");
        }
        if (!personaProyectoRepository.existsById(relacion.idPersonaProyecto())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la persona proyecto con id " + relacion.idPersonaProyecto());
        }
    }

    private void saveRelacionesCargaProyecto(Long idDetalleCargaDocente, List<RelacionCargaProyectoDTO> relaciones) {
        if (relaciones == null || relaciones.isEmpty()) {
            return;
        }
        for (RelacionCargaProyectoDTO relacion : relaciones) {
            RelacionCargaProyectoEntity entity = relacionCargaProyectoMapper.toEntity(idDetalleCargaDocente, relacion);
            entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
            entity.setFechaCambio(new Date());
            relacionCargaProyectoRepository.save(entity);
        }
    }

    @Override
    @Transactional
    public void saveCareerProfessorPreload(CargaDocentePlantaDTO dto) {
        log.info("saveCareerProfessorPreload ===> Guardando docente planta en precarga. idPersona={}, idCarga={}",
                dto != null ? dto.idPersonaGeneral() : null,
                dto != null ? dto.idCarga() : null);
        validateCareerProfessorPreload(dto);

        validatePreassignmentWriteAllowedByCarga(dto.idCarga());

        if (cargaDocenteRepository.existsByIdPersonaGeneralAndIdCargaAndIdModalidadContratacionIsNull(
                dto.idPersonaGeneral(), dto.idCarga())) {
            log.warn("saveCareerProfessorPreload ===> Docente planta duplicado. idPersona={}, idCarga={}",
                    dto.idPersonaGeneral(), dto.idCarga());
            throw new ApiException(HttpStatus.CONFLICT, "El docente ya se encuentra registrado en esta carga");
        }

        CargaDocenteEntity entity = cargaDocenteMapper.toEntityFromPlanta(dto);
        entity.setIdModalidadContratacion(null);
        entity.setIdFechasConvocatoria(null);
        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
        entity.setFechaCambio(new Date());
        entity.setEstado("0");
        entity.setVigente("1");
        applyHorasDeExcepcion(entity);
        Long idNewCargaDocente = cargaDocenteRepository.save(entity).getId();

        // Registrar el estado dentro del historial
        registerProfessorPreloadHistory(idNewCargaDocente);
        cargaBudgetService.refreshPreassignmentTotals(dto.idCarga());
        
        log.info("saveCareerProfessorPreload ===> Docente planta guardado en precarga. idCargaDocente={}", entity.getId());
    }

    private void validateCareerProfessorPreload(CargaDocentePlantaDTO dto) {
        if (dto == null
                || dto.idCarga() == null
                || dto.idConvocatoria() == null
                || dto.idPersonaGeneral() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga, convocatoria y persona son obligatorias");
        }

        if (!cargaRepository.existsByIdAndIdConvocatoria(
                dto.idCarga(), dto.idConvocatoria())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga no pertenece a la convocatoria indicada");
        }

        if (!personaGeneralRepository.existsById(dto.idPersonaGeneral())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la persona general con id " + dto.idPersonaGeneral());
        }

        Long idCoordinacion = cargaRepository.findById(dto.idCarga())
                .map(carga -> carga.getIdCoordinacion())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + dto.idCarga()));
        DocentesPlantaCoordinacionEntityId plantId = new DocentesPlantaCoordinacionEntityId();
        plantId.setIdPersonaGeneral(dto.idPersonaGeneral());
        plantId.setIdCoordinacion(idCoordinacion);
        if (!docentesPlantaCoordinacionRepository.existsById(plantId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La persona no es docente de planta de la coordinación");
        }
    }

    @Override
    @Transactional
    public void deleteProfessorActivity(Long idDetalleCargaDocente) {
        log.info("deleteProfessorActivity ===> Eliminando actividad docente. idDetalle={}",
                idDetalleCargaDocente);

        validatePreassignmentWriteAllowedByDetalle(idDetalleCargaDocente);

        DetalleCargaDocenteEntity detalle =
                detalleCargaDocenteRepository
                        .findById(idDetalleCargaDocente)
                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "No existe el detalle de carga docente con id "
                                        + idDetalleCargaDocente));
        Long idCargaDocente = detalle.getIdCargaDocente();

        detalleCargaDocenteRepository.deleteByProcedure(
                idDetalleCargaDocente,
                RegistradoPorUtils.value(Accion.DELETE));
        relacionCargaProyectoRepository.deleteByIdDetalleCargaDocente(
                idDetalleCargaDocente);
        if (idCargaDocente != null) {
            refreshCatedraContractValues(idCargaDocente);
            syncPreassignmentTotals(idCargaDocente);
        }

        log.info("deleteProfessorActivity ===> Actividad docente eliminada. idDetalle={}", idDetalleCargaDocente);
    }

    @Override
    @Transactional
    public void sendProfessorToVerification(
            EnvioVerificacionDetalleCargaDocenteDTO dto) {

        if (dto == null || dto.idCargaDocente() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La carga docente es obligatoria para enviar a verificación"
            );
        }

        Long idCargaDocente = dto.idCargaDocente();

        log.info(
                "sendProfessorToVerification ===> "
                        + "Iniciando envío para verificación. idCargaDocente={}",
                idCargaDocente
        );

        CargaDocenteEntity cargaDocente =
                cargaDocenteRepository.findById(idCargaDocente)
                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "No existe la carga docente con id "
                                        + idCargaDocente
                        ));

        validatePreassignmentWriteAllowedByCargaDocente(
                idCargaDocente
        );

        if (!"0".equals(cargaDocente.getEstado())
                && !"3".equals(cargaDocente.getEstado())) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Solo se pueden enviar para verificación docentes "
                            + "en estado En registro o Devuelto"
            );
        }

        List<DetalleCargaDocenteDTO> detallesActualizados =
                dto.detallesActualizados() != null
                        ? dto.detallesActualizados()
                        : List.of();

        List<DetalleCargaDocenteItemDTO> detallesNuevos =
                dto.detallesNuevos() != null
                        ? dto.detallesNuevos()
                        : List.of();

        // Reutilizamos el guardado existente, no la aprobación.
        for (DetalleCargaDocenteDTO detalle : detallesActualizados) {
            updateDetailProfessorPreload(detalle);
        }

        if (!detallesNuevos.isEmpty()) {
            saveDetailProfessorPreload(
                    new DetalleCargaDocenteFormularioDTO(
                            idCargaDocente,
                            detallesNuevos
                    )
            );
        }

        // Las validaciones consultan la distribución ya actualizada,
        // siempre dentro de esta misma transacción.
        detalleCargaDocenteRepository.flush();
        relacionCargaProyectoRepository.flush();

        // Conservamos la regla vigente de proyectos para Planta.
        validatePlantaHasCteiOrIsuProject(cargaDocente);

        int updated =
                cargaDocenteRepository.sendProfessorToVerificationById(
                        idCargaDocente,
                        RegistradoPorUtils.value(Accion.UPDATE)
                );

        if (updated != 1) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No fue posible enviar el docente para verificación. "
                            + "Actualice la información y vuelva a intentarlo"
            );
        }

        // Sincronizamos la entidad para que el historial registre estado 1.
        cargaDocente.setEstado("1");

        registerProfessorPreloadHistory(
                idCargaDocente
        );

        log.info(
                "sendProfessorToVerification ===> "
                        + "Docente enviado para verificación. idCargaDocente={}",
                idCargaDocente
        );
    }

    @Override
    @Transactional
    public void verifyProfessor(
            Long idCargaDocente,
            ObservacionCargaDocenteDTO dto) {

        reviewProfessorVerification(
                idCargaDocente,
                dto,
                "2"
        );
    }

    @Override
    @Transactional
    public void declineProfessorVerification(
            Long idCargaDocente,
            ObservacionCargaDocenteDTO dto) {

        reviewProfessorVerification(
                idCargaDocente,
                dto,
                "3"
        );
    }

    private void reviewProfessorVerification(
            Long idCargaDocente,
            ObservacionCargaDocenteDTO dto,
            String estadoDestino) {

        if (idCargaDocente == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El id de la carga docente es obligatorio"
            );
        }

        if (!"2".equals(estadoDestino) && !"3".equals(estadoDestino)) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El estado de destino no es válido para la revisión"
            );
        }

        AuthUserDetails user;

        try {
            user = SecurityUtils.requireUser();
        } catch (IllegalStateException ex) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    ex.getMessage()
            );
        }

        if (!hasRole(user, ROL_DESARROLLO)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Solo Desarrollo académico puede verificar o devolver docentes"
            );
        }

        if (user.getIdPersonaGeneral() == null) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "El token no trae idPersona"
            );
        }

        String observacion = normalizeHistorialCargaDocenteObservacion(
                dto != null ? dto.observacion() : null
        );

        CargaDocenteEntity cargaDocente = cargaDocenteRepository
                .findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga docente con id " + idCargaDocente
                ));

        validatePreassignmentWriteAllowedByCargaDocente(
                idCargaDocente
        );

        if (!"1".equals(cargaDocente.getEstado())) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "El docente debe estar en estado Para verificar para realizar esta acción"
            );
        }

        cargaDocente.setEstado(estadoDestino);
        cargaDocente.setRegistradoPor(
                RegistradoPorUtils.value(Accion.UPDATE)
        );
        cargaDocente.setFechaCambio(new Date());

        cargaDocenteRepository.save(cargaDocente);

        registerProfessorPreloadHistory(
                idCargaDocente,
                observacion,
                ROL_DESARROLLO
        );

        log.info(
                "reviewProfessorVerification ===> Revisión registrada. "
                        + "idCargaDocente={}, estadoDestino={}, idPersona={}",
                idCargaDocente,
                estadoDestino,
                user.getIdPersonaGeneral()
        );
    }

    @Override
    @Transactional
    public void disapproveProfessorActivityDistribution(Long idCargaDocente) {
        log.info(
                "disapproveProfessorActivityDistribution ===> Iniciando desaprobación de distribución. idCargaDocente={}", idCargaDocente
        );

        validatePreassignmentWriteAllowedByCargaDocente(idCargaDocente);

        CargaDocenteEntity cargaDocente = cargaDocenteRepository.findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga docente con id " + idCargaDocente
                ));

        if ("0".equals(cargaDocente.getEstado())) {
            log.info(
                    "disapproveProfessorActivityDistribution ===> La preasignación ya estaba desaprobada. idCargaDocente={}", idCargaDocente
            );
            return;
        }

        cargaDocente.setEstado("0");
        cargaDocente.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
        cargaDocente.setFechaCambio(new Date());

        cargaDocenteRepository.save(cargaDocente);

        registerProfessorPreloadHistory(idCargaDocente);

        log.info(
                "disapproveProfessorActivityDistribution ===> Distribución desaprobada correctamente. idCargaDocente={}", idCargaDocente
        );
    }

    private boolean isDocentePlanta(CargaDocenteEntity cargaDocente) {
        Long idPersonaGeneral = cargaDocente.getIdPersonaGeneral();
        if (idPersonaGeneral == null) {
            return false;
        }
        return trabajadorLaborRepository.existsPlantVigenteByIdPersonaGeneral(idPersonaGeneral);
    }

    private String normalizeUpperText(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }

        return java.text.Normalizer
                .normalize(value, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toUpperCase();
    }

    @Override
    @Transactional
    public void approveProfessorsPreassignment(Long idCarga) {
        log.info("approveProfessorsPreassignment ===> Aprobando preasignación docente. idCarga={}",
                idCarga);

        if (idCarga == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "La carga es obligatoria para aprobar la preasignación");
        }

        validatePreassignmentWriteAllowedByCarga(idCarga);

        List<Long> idsProfessorsPreassignment = cargaDocenteRepository.findIdsPreassignmentsByIdCarga(idCarga);

        int updated = cargaDocenteRepository.approvePreassignmentByIds(
                idsProfessorsPreassignment,
                RegistradoPorUtils.value(Accion.UPDATE)
        );

        if (updated == 0) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No fue posible aprobar la preasignación de los docentes");
        }

        for (Long idCargaDocente : idsProfessorsPreassignment) {
                CargaDocenteEntity entity = findCargaDocenteOrThrow(idCargaDocente);
                entity.setHoras(toHorasString(sumHorasActividades(idCargaDocente)));
                entity.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
                entity.setFechaCambio(new Date());
                cargaDocenteRepository.save(entity);
                registerProfessorPreloadHistory(idCargaDocente);
        }

        log.info("approveProfessorsPreassignment ===> Preasignación aprobada. idCarga={}",
                idCarga);
    }
    
    // Validar que docente sea de docentePlantaCoordinacion.
    private void validatePlantaHasCteiOrIsuProject(
            CargaDocenteEntity cargaDocente) {

        if (!isDocentePlanta(cargaDocente)) {
            return;
        }

        int totalProjects = detalleCargaDocenteRepository
                .countCteiOrIsuProjectAssociationsByCargaDocente(
                        cargaDocente.getId()
                );

        if (totalProjects > 0) {
            return;
        }

        if (areCteiAndIsuExpired(cargaDocente)) {
            log.info(
                    "validatePlantaHasCteiOrIsuProject ===> " +
                    "Se permite aprobación sin proyecto porque " +
                    "CTEI e ISU están vencidos. idCargaDocente={}",
                    cargaDocente.getId()
            );
            return;
        }

        throw new ApiException(
                HttpStatus.BAD_REQUEST,
                MENSAJE_PLANTA_SIN_PROYECTO_CTEI_ISU
        );
    }

    private boolean areCteiAndIsuExpired(
                CargaDocenteEntity cargaDocente) {

            Long idCarga = cargaDocente.getIdCarga();

            if (idCarga == null) {
                return false;
            }

            CargaEntity carga = cargaRepository.findById(idCarga)
                    .orElse(null);

            if (carga == null || carga.getIdConvocatoria() == null) {
                return false;
            }

            List<FechasConvocatoriaEntity> fechas =
                    convocatoriaRepository
                            .findFechasGeneralesByConvocatoriaId(
                                    carga.getIdConvocatoria()
                            );

            boolean cteiExpired =
                    isGeneralDateExpired(fechas, "CTEI");

            boolean isuExpired =
                    isGeneralDateExpired(fechas, "ISU");

            return cteiExpired && isuExpired;
        }

        private boolean isGeneralDateExpired(
            List<FechasConvocatoriaEntity> fechas,
            String codigo) {

        if (fechas == null || fechas.isEmpty()) {
            return false;
        }

        return fechas.stream()
                .filter(fecha ->
                        codigo.equals(
                                normalizeUpperText(fecha.getCodigo())
                        )
                )
                .map(FechasConvocatoriaEntity::getFechaFin)
                .filter(Objects::nonNull)
                .anyMatch(
                        FechasConvocatoriaCalculator::isVencida
                );
    }

    @Override
    @Transactional(readOnly = true)
    public TotalPreasignacionDTO getTotalPreload(Long idCarga) {
        log.debug("getTotalPreload ===> Obteniendo total de preasignacion. idCarga={}", idCarga);
        if (idCarga == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la carga es obligatorio");
        }
        if (!cargaRepository.existsById(idCarga)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga);
        }

        List<Object[]> totalesRows = cargaDocenteRepository.findTotalPreasignacionByCargaId(idCarga);
        Object[] totales = extractTotalRow(totalesRows);

        List<TotalHorasPreasignacionDTO> horasPorTipo =totalPreasignacionMapper.toHorasDtoList(detalleCargaDocenteRepository.findTotalHorasPreasignacionByCargaId(idCarga));

        BigDecimal sumaHoras = horasPorTipo.stream()
                .map(item -> item.horas() != null ? item.horas() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        TotalesContratoCarga totalesContrato = sumInclusiveContractValues(idCarga);

        TotalPreasignacionDTO result = new TotalPreasignacionDTO(
                toLongValue(totales, 0),
                totalesContrato.totalPrestaciones(),
                totalesContrato.totalContratos(),
                totalesContrato.totalPreasignacion(),
                horasPorTipo,
                sumaHoras);

        log.info("getTotalPreload ===> Total de preasignacion obtenido. idCarga={}, totalDocentes={}, totalPreasignacion={}", idCarga, result.totalDocentes(), result.totalPreasignacion());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public HorasActividadesCargaDTO getActivitiesHours(Long idCarga) {
        log.debug("getActivitiesHours ===> Obteniendo horas de actividades. idCarga={}", idCarga);
        assertCargaExists(idCarga);
        HorasActividadesCargaDTO result = buildHorasActividadesCarga(idCarga);
        log.info("getActivitiesHours ===> Horas de actividades obtenidas. idCarga={}, totalHoras={}",
                idCarga, result.totalHoras());
        return result;
    }

    private void assertCargaExists(Long idCarga) {
        if (idCarga == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la carga es obligatorio");
        }
        if (!cargaRepository.existsById(idCarga)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga);
        }
    }

    private HorasActividadesCargaDTO buildHorasActividadesCarga(Long idCarga) {
        List<HorasActividadPadreDTO> horasPorPadre =
                horasActividadesCargaMapper.toDtoList(
                        detalleCargaDocenteRepository.findHorasPorActividadPadreByCargaId(idCarga));
        if (horasPorPadre == null) {
            horasPorPadre = Collections.emptyList();
        }
        BigDecimal sumaHoras = horasPorPadre.stream()
                .map(item -> item.horas() != null ? item.horas() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new HorasActividadesCargaDTO(horasPorPadre, sumaHoras);
    }

    private Object[] extractTotalRow(List<Object[]> totalesRows) {
        if (totalesRows == null || totalesRows.isEmpty()) {
            return null;
        }
        Object first = totalesRows.get(0);
        if (first instanceof Object[] row) {
            return row;
        }
        return totalesRows.toArray();
    }

    private Long toLongValue(Object[] row, int index) {
        BigDecimal value = toBigDecimalValue(row, index);
        return value.longValue();
    }

    private BigDecimal toBigDecimalValue(Object[] row, int index) {
        if (row == null || index >= row.length || row[index] == null) {
            return BigDecimal.ZERO;
        }
        if (row[index] instanceof BigDecimal value) {
            return value;
        }
        if (row[index] instanceof Number value) {
            return new BigDecimal(value.toString());
        }
        try {
            return new BigDecimal(row[index].toString().trim());
        } catch (NumberFormatException ex) {
            log.warn("toBigDecimalValue ===> Valor numérico inválido en total preasignación: {}", row[index]);
            return BigDecimal.ZERO;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionBusquedaDTO> listAcademicCoordinations(
            Long idPeriodoUniversidad,
            Long idConvocatoria) {
        log.debug(
                "listAcademicCoordinations ===> Listando coordinaciones académicas. idPeriodoUniversidad={}, idConvocatoria={}",
                idPeriodoUniversidad,
                idConvocatoria
        );
        validatePeriodAndCall(idPeriodoUniversidad, idConvocatoria);
        List<CoordinacionBusquedaDTO> result =
                coordinacionMapper.toBusquedaDtoList(
                        coordinacionRepository.findAcademicChildCoordinations(
                                idConvocatoria,
                                idPeriodoUniversidad
                        )
                );
        log.info(
                "listAcademicCoordinations ===> Coordinaciones académicas listadas. total={}",
                result.size()
        );
        return result;
    }

    private void validatePeriodAndCall(
            Long idPeriodoUniversidad,
            Long idConvocatoria) {
        if (idPeriodoUniversidad == null || idConvocatoria == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El periodo y la convocatoria son obligatorios"
            );
        }
        if (!convocatoriaRepository.existsById(idConvocatoria)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la convocatoria con id " + idConvocatoria
            );
        }
        if (!convocatoriaRepository.existsByIdAndIdPeriodoUniversidad(
                idConvocatoria,
                idPeriodoUniversidad)) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La convocatoria no pertenece al periodo seleccionado"
            );
        }
    }

    @Override
    public List<CoordinacionBusquedaDTO> searchCoordination(String nombre) {
        log.debug("searchCoordination ===> Buscando coordinación. nombre={}", nombre);
        String param = normalizeParam(nombre);
        if(param == null || param.length() < 2) {
            log.debug("searchCoordination ===> Búsqueda de coordinación sin criterios válidos");
            return Collections.emptyList();
        }

        List<CoordinacionBusquedaDTO> result = coordinacionMapper.toBusquedaDtoList(coordinacionRepository.searchCoordination(param));
        log.info("searchCoordination ===> Coordinaciones encontradas. total={}", result.size());
        return result;
    }

    @Override
    public List<CoordinacionBusquedaDTO> searchCoordinationForRestriction(String nombre, Long idConvocatoria) {
        log.debug(
                "searchCoordinationForRestriction ===> Buscando coordinación disponible para restricción. nombre={}, idConvocatoria={}",
                nombre,
                idConvocatoria
        );

        String param = normalizeParam(nombre);

        if (param == null || param.length() < 2) {
            log.debug("searchCoordinationForRestriction ===> Búsqueda sin criterios válidos");
            return Collections.emptyList();
        }

        if (idConvocatoria == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La convocatoria es obligatoria para buscar coordinaciones disponibles"
            );
        }

        List<CoordinacionBusquedaDTO> result = coordinacionMapper.toBusquedaDtoList(
                coordinacionRepository.searchCoordinationAvailableForRestriction(
                        param,
                        idConvocatoria
                )
        );

        log.info(
                "searchCoordinationForRestriction ===> Coordinaciones disponibles encontradas. idConvocatoria={}, total={}",
                idConvocatoria,
                result.size()
        );

        return result;
    }

    @Override
    @Transactional
    public void saveCoordinationRestriction(CoordinacionRestriccionFormularioDTO dto) {
        log.info(
                "saveCoordinationRestriction ===> Guardando restricción. idCoordinacion={}, idFechasConvocatoria={}",
                dto != null ? dto.idCoordinacion() : null,
                dto != null ? dto.idFechasConvocatoria() : null
        );

        validateCoordinationRestriction(dto);

        if (!coordinacionRepository.existsById(dto.idCoordinacion())) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la coordinacion con id " + dto.idCoordinacion()
            );
        }

        if (!fechasConvocatoriaRepository.existsById(dto.idFechasConvocatoria())) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la fecha de convocatoria con id " + dto.idFechasConvocatoria()
            );
        }

        Long idConvocatoria = resolveConvocatoriaIdFromFecha(dto.idFechasConvocatoria());

        validateCoordinationAvailableForRestriction(
                dto.idCoordinacion(),
                idConvocatoria,
                null
        );

        ensureCargaForRestriction(
                dto.idCoordinacion(),
                idConvocatoria
        );

        RestriccionPorCoordinacionEntity restriccion =
                restriccionPorCoordinacionMapper.toEntity(dto);

        restriccion.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
        restriccion.setFechaCambio(new Date());

        restriccionPorCoordinacionRepository.save(restriccion);

        convocatoriaEstadoService.syncEstadoConvocatoriaByFecha(
                dto.idFechasConvocatoria()
        );

        log.info(
                "saveCoordinationRestriction ===> Restricción guardada. id={}, idCoordinacion={}, idConvocatoria={}",
                restriccion.getId(),
                dto.idCoordinacion(),
                idConvocatoria
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionRestriccionDTO> listCoordinationRestriction(Long idConvocatoria) {
        log.debug("listCoordinationRestriction ===> Listando restricciones. idConvocatoria={}", idConvocatoria);
        
        List<CoordinacionRestriccionDTO> result = restriccionPorCoordinacionMapper.toDtoList(restriccionPorCoordinacionRepository.findAllWithCoordinacion(idConvocatoria));
        log.info("listCoordinationRestriction ===> Restricciones listadas. idConvocatoria={}, total={}", idConvocatoria, result.size());
        return result;
    }

    private Long resolveConvocatoriaIdFromFecha(Long idFechasConvocatoria) {
        return restriccionPorCoordinacionRepository
                .findConvocatoriaIdByFechaId(idFechasConvocatoria)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "No fue posible identificar la convocatoria asociada a la fecha seleccionada"
                ));
    }

    private void validateCoordinationAvailableForRestriction(
            Long idCoordinacion,
            Long idConvocatoria,
            Long idRestriccionActual) {
        Long totalAsignadasOtraConvocatoria =
                cargaRepository.countAssignedToAnotherPreloadCall(
                        idCoordinacion,
                        idConvocatoria
                );

        if (totalAsignadasOtraConvocatoria != null
                && totalAsignadasOtraConvocatoria > 0) {
            log.warn(
                    "validateCoordinationAvailableForRestriction ===> Coordinación asociada a otra convocatoria. idCoordinacion={}, idConvocatoria={}",
                    idCoordinacion,
                    idConvocatoria
            );

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "La coordinación ya se encuentra asociada a otra convocatoria del mismo periodo"
            );
        }

        Long totalRestricciones = idRestriccionActual == null
                ? restriccionPorCoordinacionRepository
                        .countByConvocatoriaAndCoordinacion(
                                idConvocatoria,
                                idCoordinacion
                        )
                : restriccionPorCoordinacionRepository
                        .countByConvocatoriaAndCoordinacionAndIdNot(
                                idConvocatoria,
                                idCoordinacion,
                                idRestriccionActual
                        );

        if (totalRestricciones != null && totalRestricciones > 0) {
            log.warn(
                    "validateCoordinationAvailableForRestriction ===> Restricción duplicada en convocatoria. idCoordinacion={}, idConvocatoria={}",
                    idCoordinacion,
                    idConvocatoria
            );

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "La coordinación ya tiene una restricción registrada en esta convocatoria"
            );
        }
    }

    private void ensureCargaForRestriction(Long idCoordinacion, Long idConvocatoria) {
        CargaEntity carga = cargaRepository
                .findFirstByIdCoordinacionAndIdConvocatoria(idCoordinacion, idConvocatoria)
                .orElseGet(CargaEntity::new);

        Long totalAsignadasOtraConvocatoria =
                cargaRepository.countAssignedToAnotherPreloadCall(
                        idCoordinacion,
                        idConvocatoria
                );
        if (totalAsignadasOtraConvocatoria != null
                && totalAsignadasOtraConvocatoria > 0) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "La coordinación ya se encuentra asociada a otra convocatoria del mismo periodo"
            );
        }

        carga.setIdCoordinacion(idCoordinacion);
        carga.setIdConvocatoria(idConvocatoria);

        if (carga.getIdEstadoCarga() == null) {
            carga.setIdEstadoCarga(resolveEstadoCargaInicialId());
        }

        carga.setRegistradoPor(RegistradoPorUtils.value(
                carga.getId() == null ? Accion.INSERT : Accion.UPDATE));
        carga.setFechaCambio(new Date());

        cargaRepository.save(carga);

        log.info(
                "ensureCargaForRestriction ===> Carga asociada para restricción. idCarga={}, idCoordinacion={}, idConvocatoria={}",
                carga.getId(),
                idCoordinacion,
                idConvocatoria
        );
    }

    @Override
    @Transactional
    public void updateCoordinationRestriction(Long id, CoordinacionRestriccionFormularioDTO dto) {
        log.info("updateCoordinationRestriction ===> Actualizando restricción id={}", id);
        validateCoordinationRestriction(dto);

        RestriccionPorCoordinacionEntity entity = restriccionPorCoordinacionRepository
                .findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la restriccion con id " + id));
        
        Long oldIdFechasConvocatoria = entity.getIdFechasConvocatoria();

        if (!coordinacionRepository.existsById(dto.idCoordinacion())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la coordinacion con id " + dto.idCoordinacion());
        }
        if (!fechasConvocatoriaRepository.existsById(dto.idFechasConvocatoria())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la fecha de convocatoria con id " + dto.idFechasConvocatoria());
        }

        Long idConvocatoria = resolveConvocatoriaIdFromFecha(dto.idFechasConvocatoria());

        validateCoordinationAvailableForRestriction(
                dto.idCoordinacion(),
                idConvocatoria,
                id
        );

        ensureCargaForRestriction(
                dto.idCoordinacion(),
                idConvocatoria
        );

        restriccionPorCoordinacionMapper.updateEntity(dto, entity);
        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
        entity.setFechaCambio(new Date());
        restriccionPorCoordinacionRepository.save(entity);

        convocatoriaEstadoService.syncEstadoConvocatoriaByFecha(oldIdFechasConvocatoria);
        convocatoriaEstadoService.syncEstadoConvocatoriaByFecha(dto.idFechasConvocatoria());

        log.info("updateCoordinationRestriction ===> Restricción actualizada. id={}", id);
    }

    @Override
    @Transactional
    public void deleteCoordinationRestriction(Long id, CoordinacionRestriccionDTO dto) {
        log.info("deleteCoordinationRestriction ===> Eliminando restricción id={}", id);
        if (dto == null || dto.id() == null || !dto.id().equals(id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de la restriccion no coincide");
        }
        if (!restriccionPorCoordinacionRepository.existsById(id)) {
            log.warn("deleteCoordinationRestriction ===> Restricción no encontrada al eliminar. id={}", id);
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la restriccion con id " + id);
        }

        Long idConvocatoria = restriccionPorCoordinacionRepository
                .findConvocatoriaIdByRestrictionId(id)
                .orElse(null);

        restriccionPorCoordinacionRepository.deleteById(id);

        convocatoriaEstadoService.syncEstadoConvocatoria(idConvocatoria);

        log.info("deleteCoordinationRestriction ===> Restricción eliminada. id={}", id);
    }

    @Override
    @Transactional
    public void bulkDeleteCoordinationRestriction(List<CoordinacionRestriccionDTO> restricciones) {
        log.info("bulkDeleteCoordinationRestriction ===> Eliminación masiva de restricciones. total={}",
                restricciones != null ? restricciones.size() : 0);
        if (restricciones == null || restricciones.isEmpty()) {
            return;
        }
        for (CoordinacionRestriccionDTO restriccion : restricciones) {
            deleteCoordinationRestriction(restriccion.id(), restriccion);
        }
        log.info("bulkDeleteCoordinationRestriction ===> Eliminación masiva de restricciones finalizada");
    }

    private void validateCoordinationRestriction(CoordinacionRestriccionFormularioDTO dto) {
        if (dto == null
                || dto.idCoordinacion() == null
                || dto.idFechasConvocatoria() == null
                || dto.fechaInicio() == null
                || dto.fechaFin() == null
                || !StringUtils.hasText(dto.estado())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinacion, fecha de convocatoria, fechas y estado son obligatorios");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ValorContratacionDTO getContractValue(Long idCargaDocente) {
        log.debug("getContractValue ===> idCargaDocente={}", idCargaDocente);

        CargaDocenteEntity cargaDocente = findCargaDocenteOrThrow(idCargaDocente);
        ValorContratacionDTO valor = calculateInclusiveContractValue(cargaDocente);
        if (valor == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "No hay datos suficientes para calcular el valor del contrato");
        }
        long cantidadDias = ValorContratacionCalculator.countInclusiveDays(
                cargaDocente.getFechaInicio(),
                cargaDocente.getFechaFin());

        log.info("getContractValue ===> id={}, dias={}, totalContrato={}",
                idCargaDocente, cantidadDias, valor.totalContrato());
        return valor;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActividadHorasResumenDTO> listActivityHours(Long idCargaDocente) {
        log.debug("listActivityHours ===> idCargaDocente={}", idCargaDocente);
        validateCargaDocenteExists(idCargaDocente);

        Map<Long, DetalleCargaDocenteListadoProjection> unicos =
                loadDetallesUnicosByCargaDocente(idCargaDocente);
        List<ActividadHorasResumenDTO> resultado =
                ResumenCargaAssembler.buildActivityHours(
                        ResumenCargaAssembler.fromCargaList(
                                unicos.values()));
        log.info("listActivityHours ===> id={}, totalTipos={}", idCargaDocente, resultado.size());
        return resultado;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CentroCostoResumenDTO> listCostCenters(Long idCargaDocente) {
        log.debug("listCostCenters ===> idCargaDocente={}", idCargaDocente);
        CargaDocenteEntity cargaDocente = findCargaDocenteOrThrow(idCargaDocente);
        ValorContratacionDTO valor = calculateInclusiveContractValue(cargaDocente);
        BigDecimal totalContrato = valor != null
                ? valor.totalContrato()
                : BigDecimal.ZERO;
        return buildCostCenters(idCargaDocente, totalContrato);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ObservacionCargaDTO> listPreloadObservations(Long idCarga) {
        log.debug("listPreloadObservations ===> idCarga={}", idCarga);
        cargaRepository.findById(idCarga).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga));

        List<ObservacionCargaDTO> result = observacionesCargaMapper.toDtoList(observacionCargaRepository.findAllWithPreload(idCarga));
        return result;
    }

    @Override
    @Transactional
    public void markSeenObservationsByPreload(Long idCarga) {
        log.debug("updatePreloadObservations ===> Cambiando estado visto de las observaciones. idCarga={}", idCarga);
        cargaRepository.findById(idCarga).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga));

        int updated = observacionCargaRepository.updateSeenObservations(idCarga, RegistradoPorUtils.value(Accion.UPDATE));
        log.debug("updatePreloadObservations ===> Estado de observaciones cambiado. idCarga={}, updated={}", idCarga, updated);
    }

    // Validar que docente sea de docentePlantaCoordinacion.
    @Override
    @Transactional(readOnly = true)
    public ResumenCargaDocenteDTO getProfessorLoadSummary(Long idCargaDocente, String numeroPeriodo) {
        log.debug(
                "getProfessorLoadSummary ===> idCargaDocente={}",
                idCargaDocente
        );

        CargaDocenteEntity cargaDocente =
                findCargaDocenteOrThrow(idCargaDocente);

        boolean docentePlanta = isDocentePlanta(cargaDocente);

        boolean heredadoOnceMeses = OnceMesesReporteFilter.excludeInheritedInSecondPeriod(cargaDocente.getOnceMeses(), numeroPeriodo);

        ValorContratacionDTO valorContratacion =
                (docentePlanta || heredadoOnceMeses)
                        ? null
                        : calculateInclusiveContractValue(cargaDocente);

        List<ActividadHorasResumenDTO> horasActividades =
                listActivityHours(idCargaDocente);

        BigDecimal totalContrato =
                valorContratacion != null
                        ? valorContratacion.totalContrato()
                        : BigDecimal.ZERO;

        List<CentroCostoResumenDTO> centrosCosto =
                buildCostCenters(
                        idCargaDocente,
                        totalContrato
                );

        List<HistorialCargaDocenteObservacionDTO> observaciones =
        historialCargaDocenteRepository
                .findObservationsByIdCargaDocente(idCargaDocente)
                .stream()
                .map(this::toHistorialCargaDocenteObservacionDTO)
                .toList();        

        log.info(
                "getProfessorLoadSummary ===> id={}, planta={}, actividades={}, centros={}, observaciones={}",
                idCargaDocente,
                docentePlanta,
                horasActividades.size(),
                centrosCosto.size(),
                observaciones.size()
        );

        return new ResumenCargaDocenteDTO(
                idCargaDocente,
                valorContratacion,
                horasActividades,
                centrosCosto,
                observaciones
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestriccionProgramaHorasDTO> listProgramHourRestrictions(
            Long idModalidadContratacion,
            Long idCargaDocente) {
        log.debug(
                "listProgramHourRestrictions ===> idModalidad={}, idCargaDocente={}",
                idModalidadContratacion,
                idCargaDocente);

        if (idModalidadContratacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "La modalidad de contratación es obligatoria");
        }
        if (!modalidadContratacionRepository.existsById(idModalidadContratacion)) {
            throw new ApiException(HttpStatus.NOT_FOUND,
                    "No existe la modalidad de contratación");
        }

        Map<Long, String> maximosPorPrograma =
                resolveMaximosHorasPrograma(idModalidadContratacion);
        if (maximosPorPrograma.isEmpty()) {
            return List.of();
        }

        Map<Long, BigDecimal> horasAsignadasPorPrograma = Map.of();
        if (idCargaDocente != null) {
            if (!cargaDocenteRepository.existsById(idCargaDocente)) {
                throw new ApiException(HttpStatus.NOT_FOUND,
                        "No existe la carga docente con id " + idCargaDocente);
            }
            horasAsignadasPorPrograma = loadHorasAsignadasPorPrograma(
                    idCargaDocente,
                    null);
        }

        List<RestriccionProgramaHorasDTO> result = new ArrayList<>();
        for (Map.Entry<Long, String> entry : maximosPorPrograma.entrySet()) {
            BigDecimal horasAsignadas = horasAsignadasPorPrograma.getOrDefault(
                    entry.getKey(),
                    BigDecimal.ZERO);
            BigDecimal maximo = parseHorasDetalle(entry.getValue());
            BigDecimal horasDisponibles = maximo.subtract(horasAsignadas);
            if (horasDisponibles.compareTo(BigDecimal.ZERO) < 0) {
                horasDisponibles = BigDecimal.ZERO;
            }
            result.add(new RestriccionProgramaHorasDTO(
                    entry.getKey(),
                    entry.getValue(),
                    horasAsignadas,
                    horasDisponibles));
        }

        log.info(
                "listProgramHourRestrictions ===> idModalidad={}, total={}",
                idModalidadContratacion,
                result.size());
        return result;
    }

    @Override
    @Transactional
    public void endorsePreloadDean(Long idCarga) {
        log.info("endorsePreloadDean ===> Inscribiendo carga por coordinador. idCarga={}", idCarga);
        CargaEntity carga = cargaRepository.findById(idCarga).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga));
        
        validatePreassignmentWriteAllowed(carga);
        Long idEstadoInscrito = resolveEstadoCargaInscritaId();

        carga.setIdEstadoCarga(idEstadoInscrito);
        carga.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
        carga.setFechaCambio(new Date());

        cargaRepository.save(carga);
        log.info("endorsePreloadDean ===> Carga inscrita por coordinador. idCarga={}", idCarga);
    }

    @Override
    @Transactional
    public void declinePreload(Long idCarga, ObservacionDecanoDTO dto) {
        log.info("declinePreload ===> Rechazando carga. idCarga={}", idCarga);
        CargaEntity carga = cargaRepository.findById(idCarga).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga con id " + idCarga));
        
        validatePreassignmentWriteAllowed(carga);
        Long idEstadoRegistrado = resolveEstadoCargaInicialId();

        carga.setIdEstadoCarga(idEstadoRegistrado);
        carga.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
        carga.setFechaCambio(new Date());

        cargaRepository.save(carga);

        // Usuario quien registra
        AuthUserDetails user;
        String rolPersonaRegistra = null;
        try {
            user = SecurityUtils.requireUser();
        } catch (IllegalStateException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }

        if (hasRole(user, ROL_DECANO)) {
            rolPersonaRegistra = ROL_DECANO;
        } else if (hasRole(user, ROL_DESARROLLO)) {
            rolPersonaRegistra = ROL_DESARROLLO;
        }

        // Trazabilidad observaciones
        ObservacionCargaEntity observacionCarga = new ObservacionCargaEntity();

        observacionCarga.setIdCarga(idCarga);
        observacionCarga.setIdPersonaGeneralRegistra(dto.idPersonaGeneral());
        observacionCarga.setRolPersonaGeneralRegistra(rolPersonaRegistra);
        observacionCarga.setTexto(dto.observacion());
        observacionCarga.setFecha(new Date());
        observacionCarga.setVisto(0);
        observacionCarga.setRegistradoPor(
                RegistradoPorUtils.value(Accion.INSERT)
        );
        observacionCarga.setFechaCambio(new Date());

        observacionCargaRepository.save(observacionCarga);

        log.info("declinePreload ===> Carga rechazada. idCarga={}", idCarga);
    }

    @Override
    @Transactional
    public void approvePreloadDean(Long idCarga) {
        log.info(
                "approvePreloadDean ===> Aprobando carga por decano. idCarga={}",
                idCarga
        );

        CargaEntity carga = cargaRepository.findById(idCarga)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga con id " + idCarga
                ));

        Long idEstadoAprobadoDecano =
                resolveEstadoCargaAprobadoDecanoId();

        carga.setIdEstadoCarga(idEstadoAprobadoDecano);

        carga.setRegistradoPor(
                RegistradoPorUtils.value(Accion.UPDATE)
        );
        carga.setFechaCambio(new Date());

        cargaRepository.save(carga);

        log.info(
                "approvePreloadDean ===> Carga aprobada por decano. idCarga={}",
                idCarga
        );
    }

    @Override
    @Transactional
    public void approvePreloadDevelopment(Long idCarga) {
        log.info(
                "endorsePreloadDevelopment ===> Avalando carga por desarrollo académico. idCarga={}",
                idCarga
        );

        CargaEntity carga = cargaRepository.findById(idCarga)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga con id " + idCarga
                ));

        Long idEstadoAvalDesarrollo =
                resolveEstadoCargaAvalDesarrolloId();

        carga.setIdEstadoCarga(idEstadoAvalDesarrollo);

        carga.setRegistradoPor(
                RegistradoPorUtils.value(Accion.UPDATE)
        );
        carga.setFechaCambio(new Date());

        cargaRepository.save(carga);

        log.info(
                "endorsePreloadDevelopment ===> Carga avalada por desarrollo académico. idCarga={}",
                idCarga
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionDTO> findCdpRequests(
        Long idConvocatoria,
        Long idPeriodoUniversidad,
        Long idCoordinacionFacultad) {

        AuthUserDetails user = requireListadoUser();

        if (!hasRole(user, ROL_DECANO)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Las solicitudes CDP requieren rol Decano"
            );
        }

        Long idPersona = user.getIdPersonaGeneral();

        validateCdpFacultyAccess(
                idPersona,
                idCoordinacionFacultad
        );

        validateListadoFiltros(
                idConvocatoria,
                idPeriodoUniversidad
        );

        List<CoordinacionListadoProjection> projections;

        if (idConvocatoria != null) {
            projections = coordinacionRepository
                    .findByConvocatoriaForCdpDean(
                            idConvocatoria,
                            idCoordinacionFacultad
                    );
        } else {
            projections = coordinacionRepository
                    .findByPeriodoForCdpDean(
                            idPeriodoUniversidad,
                            idCoordinacionFacultad
                    );
        }

        List<CoordinacionDTO> result =
                coordinacionMapper.toDtoList(projections);

        log.info(
                "findCdpRequests ===> Solicitudes CDP listadas. "
                        + "idConvocatoria={}, idPeriodoUniversidad={}, "
                        + "idPersona={}, idCoordinacionFacultad={}, total={}",
                idConvocatoria,
                idPeriodoUniversidad,
                idPersona,
                idCoordinacionFacultad,
                result.size()
        );

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResumenSolicitudCdpDTO> findCdpRequestsForAcademics(Long idPeriodoUniversidad) {
        AuthUserDetails user = requireListadoUser();

        if (!hasRole(user, ROL_DESARROLLO) && !hasRole(user, ROL_VICERRECTORIA)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Las revisiones CDP requieren rol Desarrollo Academico o Vicerrectoria academica"
            );
        }
        if (idPeriodoUniversidad == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El periodo universitario es obligatorio");
        }

        List<String> estadoSolicitud = new ArrayList<>();
        if (hasRole(user, ROL_DESARROLLO)) {
            estadoSolicitud.add("DESARROLLO ACADEMICO");
        } else {
            estadoSolicitud.addAll(
                List.of("VICERRECTORIA ACADEMICA", "CDP APROBADO")
            );
        }

        List<ResumenSolicitudCdpProjection> projections = coordinacionRepository.findByPeriodoForCdpAcademics(idPeriodoUniversidad, estadoSolicitud);
        List<ResumenSolicitudCdpDTO> result = solicitudCdpMapper.toDtoList(projections);
        
        log.info(
                "findCdpRequestsDevelopment ===> Solicitudes CDP listadas. idPeriodoUniversidad={}",
                idPeriodoUniversidad
        );

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NovedadListadoDTO> listNovelties(String accion, Long idModalidadContratacion) {
        String accionNormalizada = StringUtils.hasText(accion)
                ? accion.trim().toUpperCase()
                : "ACTUALIZAR";

        List<NovedadEntity> novedades;
        if (idModalidadContratacion == null) {
            novedades = novedadRepository.findAllNovedadesPlantaPorAccion(accionNormalizada);
        } else {
            novedades = novedadRepository.findAllNovedadesPorAccion(accionNormalizada);
        }

        return novedadMapper.toNovedadListadoDTOList(novedades);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CdpContextDTO> getCdpContexts() {

        AuthUserDetails user = requireListadoUser();

        if (!hasRole(user, ROL_DECANO)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "El contexto CDP requiere rol Decano"
            );
        }

        Long idPersona = user.getIdPersonaGeneral();

        List<CdpContextProjection> contextos =
                coordinacionRepository.findCdpContextByPersona(
                        idPersona
                );

        if (contextos.isEmpty()) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "El Decano no tiene una facultad asociada"
            );
        }

        List<CdpContextDTO> result =
                contextos.stream()
                        .map(contexto ->
                                new CdpContextDTO(
                                        contexto.getIdCoordinacionFacultad(),
                                        contexto.getIdUnidadAcademica(),
                                        contexto.getUnidadAcademica(),
                                        contexto.getIdFacultad(),
                                        contexto.getFacultad()
                                )
                        )
                        .toList();

        log.info(
                "getCdpContexts ===> Contextos CDP obtenidos. "
                        + "idPersona={}, total={}",
                idPersona,
                result.size()
        );

        return result;
    }


    private List<CentroCostoResumenDTO> buildCostCenters(Long idCargaDocente, BigDecimal totalContrato) {
        Map<Long, DetalleCargaDocenteListadoProjection> unicos =
                loadDetallesUnicosByCargaDocente(idCargaDocente);
        return ResumenCargaAssembler.buildCostCenters(
                ResumenCargaAssembler.fromCargaList(unicos.values()),
                totalContrato);
    }

    private Map<Long, DetalleCargaDocenteListadoProjection>loadDetallesUnicosByCargaDocente(Long idCargaDocente) {
        return uniqueDetalles(detalleCargaDocenteRepository.findByIdCargaDocente(idCargaDocente));
    }

    private Map<Long, DetalleCargaDocenteListadoProjection> uniqueDetalles(
            List<DetalleCargaDocenteListadoProjection> detalles) {
        Map<Long, DetalleCargaDocenteListadoProjection> unicos = new LinkedHashMap<>();
        for (DetalleCargaDocenteListadoProjection detalle : detalles) {
            unicos.putIfAbsent(detalle.getIdDetalleCargaDocente(), detalle);
        }
        return unicos;
    }

    private List<ActividadHorasResumenDTO> listVigenteActivityHours(Long idCargaDocente) {
        Map<Long, DetalleCargaDocenteListadoProjection> unicos =
                uniqueDetalles(
                        detalleCargaDocenteRepository
                                .findVigenteDetailsByIdCargaDocente(idCargaDocente));
        return ResumenCargaAssembler.buildActivityHours(
                ResumenCargaAssembler.fromCargaList(unicos.values()));
    }

    private CargaDocenteEntity findCargaDocenteOrThrow(Long idCargaDocente) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de carga docente es obligatorio");
        }
        return cargaDocenteRepository.findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente con id " + idCargaDocente));
    }

    private void validateCargaDocenteExists(Long idCargaDocente) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El id de carga docente es obligatorio");
        }
        if (!cargaDocenteRepository.existsById(idCargaDocente)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente con id " + idCargaDocente);
        }
    }

    private BigDecimal resolveAsignacionSalarialContrato(CargaDocenteEntity cargaDocente) {
        if (cargaDocente.getSalario() != null) {
            return cargaDocente.getSalario();
        }
        BigDecimal valorPunto = cargaDocente.getValorPunto();
        if (valorPunto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente no tiene asignacion salarial ni valor del punto");
        }
        BigDecimal puntos = resolvePuntosDocenteContrato(cargaDocente);
        return puntos.multiply(valorPunto)
                .setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
    }

    private BigDecimal resolvePuntosDocenteContrato(
            CargaDocenteEntity cargaDocente) {
        if (!StringUtils.hasText(cargaDocente.getPuntos())) {
            return PUNTOS_DOCENTE_DEFAULT;
        }
        try {
            return new BigDecimal(cargaDocente.getPuntos().trim());
        } catch (NumberFormatException ex) {
            return PUNTOS_DOCENTE_DEFAULT;
        }
    }

    private void applyInclusiveContractValues(CargaDocenteEntity entity) {
        ValorContratacionDTO valor = calculateInclusiveContractValue(entity);
        if (valor == null) {
            if (entity != null
                    && isFormaPagoCatedra(entity.getIdModalidadContratacion())) {
                entity.setValorContrato(null);
                entity.setValorPrestaciones(null);
                entity.setTotalContrato(null);
                entity.setSalario(null);
            }
            return;
        }
        entity.setValorContrato(valor.valorContrato());
        entity.setValorPrestaciones(valor.totalPrestaciones());
        entity.setTotalContrato(valor.totalContrato());
        if (isFormaPagoCatedra(entity.getIdModalidadContratacion())) {
            entity.setSalario(valor.salario());
        }
    }

    private TotalesContratoCarga sumInclusiveContractValues(Long idCarga) {
        CargaEntity carga = findCarga(idCarga);
        String periodo = findPeriodoUniversidad(carga);

        BigDecimal totalPrestaciones = BigDecimal.ZERO;
        BigDecimal totalContratos = BigDecimal.ZERO;
        List<CargaDocenteEntity> docentes =
                cargaDocenteRepository.findByIdCargaWithoutNoveltyProfessors(idCarga);
        for (CargaDocenteEntity docente : docentes) {
            if (!shouldIncludeInBudget(docente, periodo)) {
                continue;
            }

            ValorContratacionDTO valor =
                    calculateInclusiveContractValue(docente);
            if (valor == null) {
                continue;
            }
            totalPrestaciones = totalPrestaciones.add(
                    valor.totalPrestaciones());
            totalContratos = totalContratos.add(valor.valorContrato());
        }
        BigDecimal totalPreasignacion = totalPrestaciones
                .add(totalContratos)
                .setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        return new TotalesContratoCarga(
                totalPrestaciones.setScale(
                        ESCALA_MONETARIA, RoundingMode.HALF_UP),
                totalContratos.setScale(
                        ESCALA_MONETARIA, RoundingMode.HALF_UP),
                totalPreasignacion);
    }

    private ValorContratacionDTO calculateInclusiveContractValue(
            CargaDocenteEntity entity) {
        if (!canCalculateContractValue(entity)) {
            return null;
        }
        if (isFormaPagoCatedra(entity.getIdModalidadContratacion())) {
            return ValorContratacionCalculator.calculateCatedra(
                    resolveHorasSemanalesCatedra(entity),
                    parseHorasDetalle(entity.getSemanas()),
                    entity.getValorHora(),
                    entity.getFechaInicio(),
                    entity.getFechaFin());
        }
        BigDecimal asignacion = resolveAsignacionSalarialContrato(entity);
        return ValorContratacionCalculator.calculate(
                asignacion,
                entity.getFechaInicio(),
                entity.getFechaFin());
    }

    // Validar que docente sea de docentePlantaCoordinacion.
    private boolean canCalculateContractValue(CargaDocenteEntity entity) {
        if (entity == null || isDocentePlanta(entity)) {
            return false;
        }
        if (entity.getFechaInicio() == null
                || entity.getFechaFin() == null) {
            return false;
        }
        if (isFormaPagoCatedra(entity.getIdModalidadContratacion())) {
            return entity.getValorHora() != null
                    && parseHorasDetalle(entity.getSemanas())
                            .compareTo(BigDecimal.ZERO) > 0
                    && resolveHorasSemanalesCatedra(entity)
                            .compareTo(BigDecimal.ZERO) > 0;
        }
        if (entity.getSalario() != null) {
            return true;
        }
        return entity.getValorPunto() != null
                && StringUtils.hasText(entity.getPuntos());
    }

    private boolean isFormaPagoCatedra(Long idModalidadContratacion) {
        String formaPago = resolveFormaPago(idModalidadContratacion);
        return ValorContratacionCalculator.isCatedra(formaPago);
    }

    private void refreshCatedraContractValues(Long idCargaDocente) {
        CargaDocenteEntity entity = findCargaDocenteOrThrow(idCargaDocente);
        if (!isFormaPagoCatedra(entity.getIdModalidadContratacion())) {
            return;
        }
        BigDecimal horas = sumHorasActividades(idCargaDocente);
        entity.setHoras(toHorasString(horas));
        applyInclusiveContractValues(entity);
        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
        entity.setFechaCambio(new Date());
        cargaDocenteRepository.save(entity);
    }

    private void syncPreassignmentTotals(Long idCargaDocente) {
        CargaDocenteEntity entity = findCargaDocenteOrThrow(idCargaDocente);
        cargaBudgetService.refreshPreassignmentTotals(entity.getIdCarga());
    }

    private BigDecimal resolveHorasSemanalesCatedra(CargaDocenteEntity entity) {
        BigDecimal stored = parseHorasDetalle(entity.getHoras());
        if (stored.compareTo(BigDecimal.ZERO) > 0) {
            return stored;
        }
        if (entity.getId() == null) {
            return BigDecimal.ZERO;
        }
        return sumHorasActividades(entity.getId());
    }

    private BigDecimal sumHorasActividades(Long idCargaDocente) {
        Map<Long, DetalleCargaDocenteListadoProjection> unicos =
                loadDetallesUnicosByCargaDocente(idCargaDocente);
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleCargaDocenteListadoProjection detalle : unicos.values()) {
            total = total.add(parseHorasDetalle(detalle.getHoras()));
        }
        return total;
    }

    private String toHorasString(BigDecimal horas) {
        if (horas == null) {
            return null;
        }
        return horas.stripTrailingZeros().toPlainString();
    }

    private record TotalesContratoCarga(
            BigDecimal totalPrestaciones,
            BigDecimal totalContratos,
            BigDecimal totalPreasignacion) {
    }

    private BigDecimal parseHorasDetalle(String horas) {
        return ResumenCargaAssembler.parseHoras(horas);
    }

    private HistorialCargaDocenteObservacionDTO toHistorialCargaDocenteObservacionDTO(
            HistorialCargaDocenteObservacionProjection projection) {

        return new HistorialCargaDocenteObservacionDTO(
                projection.getIdHistorial(),
                projection.getIdPersonaGeneral(),
                projection.getNombrePersonaGeneral(),
                projection.getRolPersonaGeneral(),
                projection.getObservacion(),
                projection.getFecha(),
                projection.getEstado()
        );
    }

    private void validateCdpFacultyAccess(
            Long idPersonaGeneral,
            Long idCoordinacionFacultad) {

        if (idCoordinacionFacultad == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La facultad es obligatoria"
            );
        }

        Long idCoordinacionAsociada =
                coordinacionRepository
                        .findCdpFacultyCoordinationIdByPersonaAndId(
                                idPersonaGeneral,
                                idCoordinacionFacultad
                        );

        if (idCoordinacionAsociada == null) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "La facultad seleccionada no está asociada al Decano autenticado"
            );
        }
    }

    private BigDecimal parseDecimal(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return new BigDecimal(value.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private boolean perteneceActividad(DetalleCargaDocenteListadoProjection detalle, Long idActividad) {
        Long idPadre = detalle.getIdTipoActividadPadre();
        if (idPadre != null) {
            return idPadre.equals(idActividad);
        }

        return Objects.equals(detalle.getIdTipoActividadResuelto(), idActividad);
    }

    private String resolveDescripcionActividadPtd(DetalleCargaDocenteListadoProjection detalle) {
        String codigo = detalle.getCodigoTipoActividadPadre();
        if ("FAD".equalsIgnoreCase(codigo)) {
            return detalle.getNombreMateria() +  " - " + detalle.getNombreGrupo();
        }

        return detalle.getNombreProyecto();
    }

    private List<ActividadPtdDTO> toPtdActivitiesDto(List<TipoActividadDTO> actividades, Map<Long, DetalleCargaDocenteListadoProjection> unicos) {
        return actividades.stream()
            .map(actividad -> {
                if ("PTD".equalsIgnoreCase(actividad.codigo())) {
                    DetalleActividadPtdDTO detallePtd = new DetalleActividadPtdDTO(null, null, actividad.descripcion());

                    return new ActividadPtdDTO(
                        actividad.id(),
                        actividad.codigo(),
                        List.of(detallePtd),
                        actividad.nombre(),
                        actividad.nombre(),
                        null
                    );
                };

                List<DetalleCargaDocenteListadoProjection> detalles = unicos.values().stream()
                    .filter(detalle -> perteneceActividad(detalle, actividad.id()))
                    .toList();
        
                List<DetalleActividadPtdDTO> detallesDto = detalles.stream()
                    .map(detalle -> new DetalleActividadPtdDTO(
                        detalle.getIdDetalleCargaDocente(),
                        detalle.getEsDeNovedad().orElse(null),
                        resolveDescripcionActividadPtd(detalle)
                    ))
                    .toList();
                
                BigDecimal totalHoras = detalles.stream()
                    .map(DetalleCargaDocenteListadoProjection::getHoras)
                    .filter(Objects::nonNull)
                    .map(this::parseDecimal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                String criterio = "FAD".equalsIgnoreCase(actividad.codigo())
                    ? detalles.stream()
                        .map(DetalleCargaDocenteListadoProjection::getNombreTipoActividad)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse(actividad.nombre())
                    : actividad.nombre();
                
                return new ActividadPtdDTO(
                    actividad.id(),
                    actividad.codigo(),
                    detallesDto,
                    criterio,
                    actividad.nombre(),
                    totalHoras
                );
            })
        .toList();
    }

    private CargaEntity findCarga(Long idCarga) {
        if (idCarga == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La carga es obligatoria");
        }
        return cargaRepository.findById(idCarga)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga con id " + idCarga));
    }

    private String findPeriodoUniversidad(CargaEntity carga) {
        return Optional.ofNullable(carga.getConvocatoria())
                .map(ConvocatoriaEntity::getPeriodoUniversidad)
                .map(PeriodoUniversidadEntity::getPeriodo)
                .orElse(null);
    }

    private boolean shouldIncludeInBudget(CargaDocenteEntity docente, String periodoUniversidad) {
        return !OnceMesesReporteFilter.excludeInheritedInSecondPeriod(
                docente.getOnceMeses(),
                periodoUniversidad
        );
    }
}
