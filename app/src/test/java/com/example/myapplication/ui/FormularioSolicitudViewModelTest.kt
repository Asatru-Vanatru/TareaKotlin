package com.example.myapplication.ui

import com.example.myapplication.data.local.HistorialEntity
import com.example.myapplication.data.local.Rol
import com.example.myapplication.data.local.SolicitudEntity
import com.example.myapplication.data.local.UsuarioEntity
import com.example.myapplication.data.repository.SolicitudRepository
import com.example.myapplication.data.repository.UsuarioRepository
import com.example.myapplication.ui.solicitud.SolicitudViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class FormularioSolicitudViewModelTest : StringSpec({
    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val cliente = UsuarioEntity(id = 3, nombre = "Cliente", clave = "c")
    val tecnico = UsuarioEntity(id = 4, nombre = "Tecnico", clave = "c", rol = Rol.TECNICO)
    val tester = UsuarioEntity(id = 5, nombre = "Tester", clave = "c")

    fun solicitud(id: Long, clienteId: Long, tecnicoId: Long? = null) = SolicitudEntity(
        id = id, codigo = "SOL-$id", titulo = "t$id", descripcion = "d",
        categoria = "Consulta comercial", clienteId = clienteId, tecnicoId = tecnicoId
    )

    fun repo(
        solicitudes: List<SolicitudEntity> = emptyList(),
        historial: List<HistorialEntity> = emptyList()
    ) = mockk<SolicitudRepository>(relaxed = true) {
        every { this@mockk.solicitudes } returns flowOf(solicitudes)
        every { this@mockk.historial } returns flowOf(historial)
    }

    fun usuarios() = mockk<UsuarioRepository> {
        every { usuarios } returns flowOf(listOf(cliente, tecnico, tester))
    }

    fun vm(r: SolicitudRepository, sesion: UsuarioEntity? = cliente) =
        SolicitudViewModel(r, usuarios()).apply { usarSesion(sesion) }

    "sin sesion no se ve ninguna solicitud" {
        val v = vm(repo(listOf(solicitud(1, 3))), sesion = null)
        v.solicitudes.value shouldBe emptyList()
        v.interacciones.value shouldBe emptyList()
    }

    "los cambios de campo se guardan y borran su error" {
        val v = vm(repo())
        v.guardar()
        v.uiState.value.tituloError shouldBe "El titulo es obligatorio"

        v.onTituloChange("Sin internet")
        v.onDescripcionChange("No conecta")
        v.onCategoriaChange("Reclamo")
        v.onServicioChange("Fibra")
        v.onDireccionChange("Calle 1")
        v.onEvidenciaCapturada("content://foto")

        val e = v.uiState.value
        e.titulo shouldBe "Sin internet"
        e.descripcion shouldBe "No conecta"
        e.categoria shouldBe "Reclamo"
        e.servicio shouldBe "Fibra"
        e.direccion shouldBe "Calle 1"
        e.evidenciaUri shouldBe "content://foto"
        e.tituloError shouldBe null
        e.descripcionError shouldBe null
        e.categoriaError shouldBe null
        e.servicioError shouldBe null
        e.direccionError shouldBe null
    }

    "guardar vacio marca todos los campos obligatorios y no guarda" {
        val r = repo()
        val v = vm(r)

        v.guardar()

        val e = v.uiState.value
        e.tituloError shouldBe "El titulo es obligatorio"
        e.descripcionError shouldBe "La descripcion es obligatoria"
        e.categoriaError shouldBe "Debe seleccionar una categoria"
        coVerify(exactly = 0) { r.guardar(any()) }
    }

    "en categorias con servicio exige servicio y direccion" {
        val v = vm(repo())
        v.onTituloChange("t")
        v.onDescripcionChange("d")
        v.onCategoriaChange("Instalacion")

        v.guardar()

        v.uiState.value.servicioError shouldBe
            "El servicio relacionado es obligatorio para esta categoria"
        v.uiState.value.direccionError shouldBe "La direccion es obligatoria para esta categoria"
    }

    "una consulta comercial no exige servicio ni direccion" {
        val r = repo()
        val v = vm(r)
        v.onTituloChange("t")
        v.onDescripcionChange("d")
        v.onCategoriaChange("Consulta comercial")

        v.guardar()

        coVerify { r.guardar(any()) }
    }

    "guardar una solicitud valida la arma con codigo, cliente y datos limpios" {
        val r = repo()
        val guardada = slot<SolicitudEntity>()
        coEvery { r.guardar(capture(guardada)) } returns Unit
        val v = vm(r)
        v.onTituloChange("  Sin internet ")
        v.onDescripcionChange(" No conecta ")
        v.onCategoriaChange("Reclamo")
        v.onServicioChange(" Fibra ")
        v.onDireccionChange(" Calle 1 ")

        v.guardar()

        guardada.captured.codigo shouldStartWith "SOL-"
        guardada.captured.titulo shouldBe "Sin internet"
        guardada.captured.descripcion shouldBe "No conecta"
        guardada.captured.servicio shouldBe "Fibra"
        guardada.captured.direccion shouldBe "Calle 1"
        guardada.captured.clienteId shouldBe 3L
        v.uiState.value.guardadoExitosamente shouldBe true
        v.uiState.value.guardando shouldBe false

        v.consumirGuardado()
        v.uiState.value.guardadoExitosamente shouldBe false
    }

    "cargar una solicitud existente llena el formulario" {
        val r = repo()
        coEvery { r.obtenerPorId(7) } returns solicitud(7, 3).copy(
            categoria = "Reclamo", servicio = "Fibra", direccion = "Calle 1", estado = "Asignada"
        )
        val v = vm(r)

        v.cargarSolicitud(7)

        val e = v.uiState.value
        e.id shouldBe 7L
        e.codigo shouldBe "SOL-7"
        e.titulo shouldBe "t7"
        e.direccion shouldBe "Calle 1"
        e.estado shouldBe "Asignada"
    }

    "cargar el id 0 deja el formulario limpio" {
        val v = vm(repo())
        v.onTituloChange("algo")

        v.cargarSolicitud(0)

        v.uiState.value.titulo shouldBe ""
    }

    "cargar una solicitud que no existe no cambia el formulario" {
        val r = repo()
        coEvery { r.obtenerPorId(99) } returns null
        val v = vm(r)
        v.onTituloChange("algo")

        v.cargarSolicitud(99)

        v.uiState.value.titulo shouldBe "algo"
    }

    "eliminar pide al repositorio borrar la solicitud" {
        val r = repo()
        val s = solicitud(1, 3)

        vm(r).eliminar(s)

        coVerify { r.eliminar(s) }
    }

    "el tecnico ve y recibe solo lo que le asignaron, y el historial acompana" {
        val asignada = solicitud(1, 3, tecnicoId = 4)
        val ajena = solicitud(2, 3)
        val movimiento = HistorialEntity(solicitudId = 1, estadoAnterior = "a", estadoNuevo = "b")
        val otro = HistorialEntity(solicitudId = 2, estadoAnterior = "a", estadoNuevo = "b")
        val v = vm(repo(listOf(asignada, ajena), listOf(movimiento, otro)), sesion = tecnico)

        v.asignadasAMi.first { it.isNotEmpty() }.map { it.id } shouldBe listOf(1L)
        v.historial.first { it.isNotEmpty() } shouldBe listOf(movimiento)
    }

    "soporte ve el historial de todas las solicitudes" {
        val soporte = UsuarioEntity(id = 9, nombre = "Soporte", clave = "c", rol = Rol.SOPORTE)
        val movimiento = HistorialEntity(solicitudId = 2, estadoAnterior = "a", estadoNuevo = "b")
        val v = vm(repo(listOf(solicitud(2, 3)), listOf(movimiento)), sesion = soporte)

        v.historialSoporte.first { it.isNotEmpty() } shouldBe listOf(movimiento)
    }

    "expone los tecnicos y los nombres de usuario" {
        val v = vm(repo())

        v.tecnicos.first { it.isNotEmpty() } shouldBe listOf(tecnico)
        v.nombres.first { it.isNotEmpty() }[3L] shouldBe "Cliente"
    }

    "sin sesion asignar no hace nada y el mensaje se puede consumir" {
        val r = repo()
        val v = vm(r, sesion = null)

        v.asignarTecnico(solicitud(1, 3), tecnico)
        coVerify(exactly = 0) { r.asignarTecnico(any(), any(), any()) }

        val v2 = vm(r)
        coEvery { r.asignarTecnico(any(), any(), any()) } returns false
        v2.asignarTecnico(solicitud(1, 3), tecnico)
        v2.mensaje.value shouldBe "No tienes permiso para asignar esa solicitud"
        v2.consumirMensaje()
        v2.mensaje.value shouldBe null
    }
})
