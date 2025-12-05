package org.example.di;

import org.example.controller.*;
import org.example.repository.*;
import org.example.routes.*;
import org.example.service.*;

public class AppModule {

    public static UserRoutes initUser() {
        UserRepository userRepo = new UserRepository();
        EmailService emailService = new EmailService();
        UserService userService = new UserService(userRepo, emailService);
        UserController userController = new UserController(userService);
        return new UserRoutes(userController);
    }

    public static PerfilMusicoRoutes initPerfilMusico() {
        PerfilMusicoRepository perfilRepo = new PerfilMusicoRepository();
        CloudinaryService cloudinaryService = new CloudinaryService();

        SolicitudCotizacionRepository solicitudRepo = new SolicitudCotizacionRepository();
        ContratacionRepository contratacionRepo = new ContratacionRepository();

        PerfilMusicoService perfilService = new PerfilMusicoService(
                perfilRepo,
                cloudinaryService,
                solicitudRepo,
                contratacionRepo
        );

        PerfilMusicoController perfilController = new PerfilMusicoController(perfilService);
        return new PerfilMusicoRoutes(perfilController);
    }

    public static PaqueteRoutes initPaquete() {
        PaqueteRepository paqueteRepo = new PaqueteRepository();
        PaqueteService paqueteService = new PaqueteService(paqueteRepo);
        PaqueteController paqueteController = new PaqueteController(paqueteService);
        return new PaqueteRoutes(paqueteController);
    }

    public static RecursoRoutes initRecurso() {
        CloudinaryService cloudinaryService = new CloudinaryService();
        RecursoRepository recursoRepository = new RecursoRepository();
        RecursoService recursoService = new RecursoService(recursoRepository, cloudinaryService);
        RecursoController recursoController = new RecursoController(recursoService);
        return new RecursoRoutes(recursoController);
    }

    public static SolicitudCotizacionRoutes initSolicitudCotizacion() {
        SolicitudCotizacionRepository repo = new SolicitudCotizacionRepository();
        CotizacionRepository cotRepo = new CotizacionRepository();
        ContratacionRepository conRepo = new ContratacionRepository();

        BloqueoAgendaRepository bloqueoRepo = new BloqueoAgendaRepository();

        SolicitudCotizacionService service = new SolicitudCotizacionService(repo, cotRepo, conRepo, bloqueoRepo);

        SolicitudCotizacionController controller = new SolicitudCotizacionController(service);
        return new SolicitudCotizacionRoutes(controller);
    }

    public static ReseniaRoutes initResenia() {
        ReseniaRepository reseniaRepo = new ReseniaRepository();
        PerfilMusicoRepository perfilRepo = new PerfilMusicoRepository();
        ReseniaService service = new ReseniaService(reseniaRepo, perfilRepo);
        ReseniaController controller = new ReseniaController(service);
        return new ReseniaRoutes(controller);
    }

    public static CotizacionRoutes initCotizacion() {
        CotizacionRepository cotRepo = new CotizacionRepository();
        ContratacionRepository conRepo = new ContratacionRepository();
        SolicitudCotizacionRepository solRepo = new SolicitudCotizacionRepository();
        CotizacionService service = new CotizacionService(cotRepo, conRepo, solRepo);
        CotizacionController controller = new CotizacionController(service);
        return new CotizacionRoutes(controller);
    }

    public static ContratacionRoutes initContratacion() {
        ContratacionRepository conRepo = new ContratacionRepository();
        BloqueoAgendaRepository bloqRepo = new BloqueoAgendaRepository();
        CotizacionRepository cotRepo = new CotizacionRepository();
        ContratacionService service = new ContratacionService(conRepo, bloqRepo, cotRepo);
        ContratacionController controller = new ContratacionController(service);
        return new ContratacionRoutes(controller);
    }

    public static CatalogoRoutes initCatalogo() {
        CatalogoRepository repo = new CatalogoRepository();
        CatalogoService service = new CatalogoService(repo);
        CatalogoController controller = new CatalogoController(service);
        return new CatalogoRoutes(controller);
    }

    public static ZonaServicioRoutes initZonaServicio() {
        ZonaServicioRepository repo = new ZonaServicioRepository();
        ZonaServicioService service = new ZonaServicioService(repo);
        ZonaServicioController controller = new ZonaServicioController(service);
        return new ZonaServicioRoutes(controller);
    }

    public static BloqueoAgendaRoutes initBloqueoAgenda() {
        BloqueoAgendaRepository bloqueoRepo = new BloqueoAgendaRepository();
        SolicitudCotizacionRepository solicitudRepo = new SolicitudCotizacionRepository();
        ContratacionRepository contratacionRepo = new ContratacionRepository();

        CotizacionRepository cotizacionRepo = new CotizacionRepository();

        BloqueoAgendaService service = new BloqueoAgendaService(bloqueoRepo, solicitudRepo, contratacionRepo, cotizacionRepo);

        BloqueoAgendaController controller = new BloqueoAgendaController(service);
        return new BloqueoAgendaRoutes(controller);
    }
}