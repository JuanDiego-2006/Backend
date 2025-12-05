package org.example;

import io.javalin.Javalin;
import io.javalin.plugin.bundled.CorsPluginConfig;
import org.example.routes.UserRoutes;
import org.example.di.AppModule;
import org.example.routes.PerfilMusicoRoutes;
import org.example.routes.PaqueteRoutes;
import org.example.routes.RecursoRoutes;
import org.example.routes.SolicitudCotizacionRoutes;
import org.example.routes.BloqueoAgendaRoutes;
import org.example.routes.ReseniaRoutes;
import org.example.routes.CotizacionRoutes;
import org.example.routes.ContratacionRoutes;
import org.example.routes.CatalogoRoutes;
import org.example.routes.ZonaServicioRoutes;

import java.sql.Connection;
import org.example.DBConfig.DBConfig;

public class Main {
    public static void main(String[] args) {

        try (Connection conn = DBConfig.getDataSource().getConnection()) {
            System.out.println("¡Conexión a la base de datos exitosa!");
        } catch (Exception e) {
            System.err.println("ERROR AL CONECTAR A LA BASE DE DATOS:");
            e.printStackTrace();
            return;
        }

        UserRoutes userRoutes = AppModule.initUser();
        PerfilMusicoRoutes perfilMusicoRoutes = AppModule.initPerfilMusico();
        PaqueteRoutes paqueteRoutes = AppModule.initPaquete();
        RecursoRoutes recursoRoutes = AppModule.initRecurso();
        SolicitudCotizacionRoutes solicitudRoutes = AppModule.initSolicitudCotizacion();
        BloqueoAgendaRoutes bloqueoRoutes = AppModule.initBloqueoAgenda();
        ReseniaRoutes reseniaRoutes = AppModule.initResenia();
        CotizacionRoutes cotizacionRoutes = AppModule.initCotizacion();
        ContratacionRoutes contratacionRoutes = AppModule.initContratacion();
        CatalogoRoutes catalogoRoutes = AppModule.initCatalogo();
        ZonaServicioRoutes zonaRoutes = AppModule.initZonaServicio();

        Javalin app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(CorsPluginConfig.CorsRule::anyHost);
            });
        }).start(7000);

        userRoutes.register(app);
        perfilMusicoRoutes.perfilMusico(app);
        paqueteRoutes.register(app);
        recursoRoutes.register(app);
        solicitudRoutes.register(app);
        bloqueoRoutes.register(app);
        reseniaRoutes.register(app);
        cotizacionRoutes.register(app);
        contratacionRoutes.register(app);
        catalogoRoutes.register(app);
        zonaRoutes.register(app);
    }
}