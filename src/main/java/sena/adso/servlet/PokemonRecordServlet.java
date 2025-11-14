package sena.adso.servlet;

import sena.adso.dao.PokemonRecordDAO;
import sena.adso.model.PokemonRecord;
import sena.adso.util.LocalDateAdapter;
import sena.adso.util.LocalDateTimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/pokemon")
public class PokemonRecordServlet extends HttpServlet {
    private PokemonRecordDAO dao;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        dao = new PokemonRecordDAO();
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String action = request.getParameter("action");
        Map<String, Object> jsonResponse = new HashMap<>();
        
        try {
            if (action == null) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Parámetro action requerido");
            } else {
                switch (action) {
                    case "getAll":
                        handleGetAll(response, jsonResponse);
                        break;
                    case "getById":
                        handleGetById(request, response, jsonResponse);
                        break;
                    case "search":
                        handleSearch(request, response, jsonResponse);
                        break;
                    case "getExternal":
                        handleGetExternal(request, response, jsonResponse);
                        break;
                    default:
                        jsonResponse.put("success", false);
                        jsonResponse.put("message", "Acción no válida");
                        response.getWriter().write(gson.toJson(jsonResponse));
                }
            }
        } catch (Exception e) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Error interno del servidor: " + e.getMessage());
            response.getWriter().write(gson.toJson(jsonResponse));
            e.printStackTrace();
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String action = request.getParameter("action");
        Map<String, Object> jsonResponse = new HashMap<>();
        
        try {
            if (action == null) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Parámetro action requerido");
            } else {
                switch (action) {
                    case "create":
                        handleCreate(request, response, jsonResponse);
                        break;
                    case "update":
                        handleUpdate(request, response, jsonResponse);
                        break;
                    default:
                        jsonResponse.put("success", false);
                        jsonResponse.put("message", "Acción no válida");
                        response.getWriter().write(gson.toJson(jsonResponse));
                }
            }
        } catch (Exception e) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Error interno del servidor: " + e.getMessage());
            response.getWriter().write(gson.toJson(jsonResponse));
            e.printStackTrace();
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        Map<String, Object> jsonResponse = new HashMap<>();
        
        try {
            String idParam = request.getParameter("id");
            if (idParam == null || idParam.isEmpty()) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "ID requerido para eliminar");
            } else {
                int id = Integer.parseInt(idParam);
                boolean success = dao.delete(id);
                jsonResponse.put("success", success);
                jsonResponse.put("message", success ? "Registro eliminado correctamente" : "Error al eliminar registro");
            }
        } catch (NumberFormatException e) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "ID debe ser un número válido");
        } catch (Exception e) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Error interno del servidor: " + e.getMessage());
            e.printStackTrace();
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void handleGetAll(HttpServletResponse response, Map<String, Object> jsonResponse) 
            throws IOException {
        List<PokemonRecord> records = dao.getAll();
        jsonResponse.put("success", true);
        jsonResponse.put("data", records);
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void handleGetById(HttpServletRequest request, HttpServletResponse response, 
                              Map<String, Object> jsonResponse) throws IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "ID requerido");
        } else {
            int id = Integer.parseInt(idParam);
            PokemonRecord record = dao.getById(id);
            if (record != null) {
                jsonResponse.put("success", true);
                jsonResponse.put("data", record);
            } else {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Registro no encontrado");
            }
        }
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void handleSearch(HttpServletRequest request, HttpServletResponse response, 
                             Map<String, Object> jsonResponse) throws IOException {
        String query = request.getParameter("query");
        if (query == null || query.isEmpty()) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Parámetro query requerido");
        } else {
            List<PokemonRecord> records = dao.search(query);
            jsonResponse.put("success", true);
            jsonResponse.put("data", records);
        }
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void handleGetExternal(HttpServletRequest request, HttpServletResponse response, 
                                  Map<String, Object> jsonResponse) throws IOException {
        String param = request.getParameter("param");
        if (param == null || param.isEmpty()) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Parámetro param requerido (nombre o ID del Pokémon)");
            response.getWriter().write(gson.toJson(jsonResponse));
            return;
        }
        
        try {
            // Consumir PokéAPI
            String apiUrl;
            if (param.matches("\\d+")) {
                apiUrl = "https://pokeapi.co/api/v2/pokemon/" + param;
            } else {
                apiUrl = "https://pokeapi.co/api/v2/pokemon/" + param.toLowerCase();
            }
            
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            
            int responseCode = conn.getResponseCode();
            
            if (responseCode == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder apiResponse = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    apiResponse.append(line);
                }
                br.close();
                
                // Parsear respuesta de la API
                Map<String, Object> pokemonData = gson.fromJson(apiResponse.toString(), Map.class);
                Map<String, Object> processedData = processPokemonData(pokemonData);
                
                jsonResponse.put("success", true);
                jsonResponse.put("data", processedData);
            } else if (responseCode == 404) {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Pokémon no encontrado");
            } else {
                jsonResponse.put("success", false);
                jsonResponse.put("message", "Error al conectar con PokéAPI. Código: " + responseCode);
            }
            
            conn.disconnect();
            
        } catch (IOException e) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Error al conectar con la API externa: " + e.getMessage());
            e.printStackTrace();
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void handleCreate(HttpServletRequest request, HttpServletResponse response, 
                             Map<String, Object> jsonResponse) throws IOException {
        
        BufferedReader reader = request.getReader();
        PokemonRecord record = gson.fromJson(reader, PokemonRecord.class);
        
        // Generar código único si no viene
        if (record.getCodigoRegistro() == null || record.getCodigoRegistro().isEmpty()) {
            record.setCodigoRegistro("POKE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        // Validaciones básicas
        if (record.getNombreEntrenador() == null || record.getNombreEntrenador().isEmpty()) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Nombre del entrenador es requerido");
        } else if (record.getEmailEntrenador() == null || record.getEmailEntrenador().isEmpty()) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Email del entrenador es requerido");
        } else {
            boolean success = dao.create(record);
            jsonResponse.put("success", success);
            jsonResponse.put("message", success ? "Registro creado correctamente" : "Error al crear registro");
        }
        
        response.getWriter().write(gson.toJson(jsonResponse));
    }
    
    private void handleUpdate(HttpServletRequest request, HttpServletResponse response, 
                         Map<String, Object> jsonResponse) throws IOException {
    
    String idParam = request.getParameter("id");
    System.out.println("🔄 DEBUG UPDATE - ID recibido: " + idParam);
    
    if (idParam == null || idParam.isEmpty()) {
        System.out.println("❌ ERROR UPDATE - ID vacío o nulo");
        jsonResponse.put("success", false);
        jsonResponse.put("message", "ID requerido para actualizar");
        response.getWriter().write(gson.toJson(jsonResponse));
        return;
    }
    
    try {
        BufferedReader reader = request.getReader();
        StringBuilder requestBody = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            requestBody.append(line);
        }
        
        System.out.println("📦 DEBUG UPDATE - Request Body: " + requestBody.toString());
        
        PokemonRecord record = gson.fromJson(requestBody.toString(), PokemonRecord.class);
        record.setId(Integer.parseInt(idParam));
        
        System.out.println("🎯 DEBUG UPDATE - Objeto a actualizar:");
        System.out.println("   ID: " + record.getId());
        System.out.println("   Nombre: " + record.getNombre());
        System.out.println("   Entrenador: " + record.getNombreEntrenador());
        System.out.println("   Email: " + record.getEmailEntrenador());
        System.out.println("   Apodo: " + record.getApodo());
        System.out.println("   Nivel: " + record.getNivel());
        System.out.println("   Capturado: " + record.getEsCapturado());
        
        // Validaciones básicas
        if (record.getNombreEntrenador() == null || record.getNombreEntrenador().isEmpty()) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Nombre del entrenador es requerido");
        } else if (record.getEmailEntrenador() == null || record.getEmailEntrenador().isEmpty()) {
            jsonResponse.put("success", false);
            jsonResponse.put("message", "Email del entrenador es requerido");
        } else {
            boolean success = dao.update(record);
            System.out.println("✅ DEBUG UPDATE - Resultado de update: " + success);
            jsonResponse.put("success", success);
            jsonResponse.put("message", success ? "Registro actualizado correctamente" : "Error al actualizar registro en la base de datos");
        }
        
    } catch (NumberFormatException e) {
        System.out.println("❌ ERROR UPDATE - ID no es número válido: " + e.getMessage());
        jsonResponse.put("success", false);
        jsonResponse.put("message", "ID debe ser un número válido");
    } catch (Exception e) {
        System.out.println("💥 ERROR UPDATE - Excepción: " + e.getMessage());
        e.printStackTrace();
        jsonResponse.put("success", false);
        jsonResponse.put("message", "Error interno del servidor: " + e.getMessage());
    }
    
    response.getWriter().write(gson.toJson(jsonResponse));
}
    
    private Map<String, Object> processPokemonData(Map<String, Object> pokemonData) {
        Map<String, Object> processed = new HashMap<>();
        
        // Información básica
        processed.put("id", pokemonData.get("id"));
        processed.put("name", pokemonData.get("name"));
        processed.put("height", ((Double) pokemonData.get("height")) / 10.0); // Convertir a metros
        processed.put("weight", ((Double) pokemonData.get("weight")) / 10.0); // Convertir a kg
        
        // Tipos
        List<Map<String, Object>> types = (List<Map<String, Object>>) pokemonData.get("types");
        if (types != null && !types.isEmpty()) {
            Map<String, Object> type1 = types.get(0);
            Map<String, Object> type1Data = (Map<String, Object>) type1.get("type");
            processed.put("type1", type1Data.get("name"));
            
            if (types.size() > 1) {
                Map<String, Object> type2 = types.get(1);
                Map<String, Object> type2Data = (Map<String, Object>) type2.get("type");
                processed.put("type2", type2Data.get("name"));
            } else {
                processed.put("type2", null);
            }
        }
        
        // Habilidades
        List<Map<String, Object>> abilities = (List<Map<String, Object>>) pokemonData.get("abilities");
        if (abilities != null && !abilities.isEmpty()) {
            int abilityCount = Math.min(abilities.size(), 3);
            for (int i = 0; i < abilityCount; i++) {
                Map<String, Object> ability = abilities.get(i);
                Map<String, Object> abilityData = (Map<String, Object>) ability.get("ability");
                boolean isHidden = (Boolean) ability.get("is_hidden");
                
                if (i == 0 && !isHidden) {
                    processed.put("ability1", abilityData.get("name"));
                } else if (i == 1 && !isHidden) {
                    processed.put("ability2", abilityData.get("name"));
                } else if (isHidden) {
                    processed.put("hiddenAbility", abilityData.get("name"));
                }
            }
        }
        
        // Estadísticas
        List<Map<String, Object>> stats = (List<Map<String, Object>>) pokemonData.get("stats");
        if (stats != null) {
            for (Map<String, Object> stat : stats) {
                Map<String, Object> statData = (Map<String, Object>) stat.get("stat");
                String statName = (String) statData.get("name");
                int baseStat = ((Double) stat.get("base_stat")).intValue();
                
                switch (statName) {
                    case "hp": processed.put("hp", baseStat); break;
                    case "attack": processed.put("attack", baseStat); break;
                    case "defense": processed.put("defense", baseStat); break;
                    case "special-attack": processed.put("specialAttack", baseStat); break;
                    case "special-defense": processed.put("specialDefense", baseStat); break;
                    case "speed": processed.put("speed", baseStat); break;
                }
            }
        }
        
        // Sprites
        Map<String, Object> sprites = (Map<String, Object>) pokemonData.get("sprites");
        if (sprites != null) {
            processed.put("sprite", sprites.get("front_default"));
        }
        
        return processed;
    }
}