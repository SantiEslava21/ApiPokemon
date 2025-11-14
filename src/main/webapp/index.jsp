<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Sistema de Registro de Pokémon</title>

        <!-- Bootstrap 5 CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
        <!-- DataTables CSS -->
        <link href="https://cdn.datatables.net/1.13.4/css/dataTables.bootstrap5.min.css" rel="stylesheet">
        <!-- SweetAlert2 CSS -->
        <link href="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.min.css" rel="stylesheet">
        <!-- Font Awesome -->
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">

        <style>
            .pokemon-card {
                border: 2px solid #e9ecef;
                border-radius: 10px;
                padding: 15px;
                margin-bottom: 15px;
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                color: white;
            }
            .type-badge {
                padding: 5px 10px;
                border-radius: 15px;
                font-weight: bold;
                margin-right: 5px;
            }
            .stats-bar {
                height: 8px;
                margin-bottom: 5px;
                border-radius: 4px;
            }
            .sprite-img {
                width: 96px;
                height: 96px;
                background: rgba(255,255,255,0.1);
                border-radius: 10px;
                padding: 5px;
            }
        </style>
    </head>
    <body>
        <div class="container-fluid py-4">
            <!-- Header -->
            <div class="row mb-4">
                <div class="col-12">
                    <div class="d-flex justify-content-between align-items-center">
                        <h1 class="display-4 text-primary">
                            <i class="fas fa-dragon"></i> Pokédex Personal
                        </h1>
                        <button class="btn btn-success btn-lg" data-bs-toggle="modal" data-bs-target="#pokemonModal">
                            <i class="fas fa-plus"></i> Nuevo Pokémon
                        </button>
                    </div>
                    <p class="lead text-muted">Registra y gestiona tu colección personal de Pokémon</p>
                </div>
            </div>

            <!-- Search Bar -->
            <div class="row mb-4">
                <div class="col-12">
                    <div class="card">
                        <div class="card-body">
                            <div class="row">
                                <div class="col-md-8">
                                    <div class="input-group">
                                        <input type="text" id="searchInput" class="form-control form-control-lg" 
                                               placeholder="Buscar Pokémon por nombre, entrenador o apodo...">
                                        <button class="btn btn-primary" type="button" id="searchBtn">
                                            <i class="fas fa-search"></i> Buscar
                                        </button>
                                    </div>
                                </div>
                                <div class="col-md-4">
                                    <button class="btn btn-outline-secondary w-100" id="clearSearchBtn">
                                        <i class="fas fa-sync"></i> Mostrar Todos
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Pokémon Data Card (hidden by default) -->
            <div class="row mb-4 d-none" id="pokemonDataCard">
                <div class="col-12">
                    <div class="card">
                        <div class="card-header bg-primary text-white">
                            <h5 class="mb-0"><i class="fas fa-info-circle"></i> Información del Pokémon</h5>
                        </div>
                        <div class="card-body" id="pokemonDataContent">
                            <!-- Los datos del Pokémon se cargarán aquí dinámicamente -->
                        </div>
                    </div>
                </div>
            </div>

            <!-- Records Table -->
            <div class="row">
                <div class="col-12">
                    <div class="card">
                        <div class="card-header bg-dark text-white">
                            <h5 class="mb-0"><i class="fas fa-table"></i> Mi Colección Pokémon</h5>
                        </div>
                        <div class="card-body">
                            <table id="pokemonTable" class="table table-striped table-bordered" style="width:100%">
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Pokémon</th>
                                        <th>Tipos</th>
                                        <th>Entrenador</th>
                                        <th>Apodo</th>
                                        <th>Nivel</th>
                                        <th>Capturado</th>
                                        <th>Fecha Registro</th>
                                        <th>Acciones</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <!-- Los datos se cargarán dinámicamente -->
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Modal para agregar/editar Pokémon -->
        <div class="modal fade" id="pokemonModal" tabindex="-1" aria-labelledby="pokemonModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-lg">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title" id="pokemonModalLabel">Registrar Pokémon</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body">
                        <form id="pokemonForm">
                            <input type="hidden" id="recordId">

                            <!-- Búsqueda de Pokémon -->
                            <div class="row mb-3">
                                <div class="col-12">
                                    <div class="card bg-light">
                                        <div class="card-body">
                                            <h6 class="card-title"><i class="fas fa-search"></i> Buscar Pokémon</h6>
                                            <div class="input-group">
                                                <input type="text" id="pokemonSearch" class="form-control" 
                                                       placeholder="Ingresa nombre o ID del Pokémon (ej: pikachu o 25)">
                                                <button type="button" class="btn btn-primary" id="searchPokemonBtn">
                                                    <i class="fas fa-search"></i> Buscar
                                                </button>
                                            </div>
                                            <small class="text-muted">Usa la PokéAPI para obtener información del Pokémon</small>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <!-- Información del Pokémon -->
                            <div class="row">
                                <div class="col-md-6">
                                    <div class="mb-3">
                                        <label for="nombre" class="form-label">Nombre del Pokémon *</label>
                                        <input type="text" class="form-control" id="nombre" name="nombre" required>
                                    </div>

                                    <div class="row">
                                        <div class="col-md-6">
                                            <div class="mb-3">
                                                <label for="tipo1" class="form-label">Tipo Primario</label>
                                                <input type="text" class="form-control" id="tipo1" name="tipo1">
                                            </div>
                                        </div>
                                        <div class="col-md-6">
                                            <div class="mb-3">
                                                <label for="tipo2" class="form-label">Tipo Secundario</label>
                                                <input type="text" class="form-control" id="tipo2" name="tipo2">
                                            </div>
                                        </div>
                                    </div>

                                    <div class="row">
                                        <div class="col-md-6">
                                            <div class="mb-3">
                                                <label for="altura" class="form-label">Altura (m)</label>
                                                <input type="number" step="0.1" class="form-control" id="altura" name="altura">
                                            </div>
                                        </div>
                                        <div class="col-md-6">
                                            <div class="mb-3">
                                                <label for="peso" class="form-label">Peso (kg)</label>
                                                <input type="number" step="0.1" class="form-control" id="peso" name="peso">
                                            </div>
                                        </div>
                                    </div>
                                </div>

                                <div class="col-md-6">
                                    <div class="mb-3 text-center">
                                        <img id="spritePreview" src="" alt="Sprite" class="img-fluid" style="max-width: 150px; display: none;">
                                    </div>

                                    <div class="mb-3">
                                        <label for="pokemonId" class="form-label">ID Pokémon</label>
                                        <input type="number" class="form-control" id="pokemonId" name="pokemonId">
                                    </div>

                                    <div class="mb-3">
                                        <label for="spriteUrl" class="form-label">URL del Sprite</label>
                                        <input type="text" class="form-control" id="spriteUrl" name="spriteUrl">
                                    </div>
                                </div>
                            </div>

                            <!-- Estadísticas -->
                            <div class="row mb-3">
                                <div class="col-12">
                                    <h6 class="border-bottom pb-2">Estadísticas Base</h6>
                                    <div class="row">
                                        <div class="col-md-2">
                                            <label class="form-label">HP</label>
                                            <input type="number" class="form-control" id="hp" name="hp">
                                        </div>
                                        <div class="col-md-2">
                                            <label class="form-label">Ataque</label>
                                            <input type="number" class="form-control" id="ataque" name="ataque">
                                        </div>
                                        <div class="col-md-2">
                                            <label class="form-label">Defensa</label>
                                            <input type="number" class="form-control" id="defensa" name="defensa">
                                        </div>
                                        <div class="col-md-2">
                                            <label class="form-label">Ataque Esp.</label>
                                            <input type="number" class="form-control" id="ataqueEspecial" name="ataqueEspecial">
                                        </div>
                                        <div class="col-md-2">
                                            <label class="form-label">Defensa Esp.</label>
                                            <input type="number" class="form-control" id="defensaEspecial" name="defensaEspecial">
                                        </div>
                                        <div class="col-md-2">
                                            <label class="form-label">Velocidad</label>
                                            <input type="number" class="form-control" id="velocidad" name="velocidad">
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <!-- Habilidades -->
                            <div class="row mb-3">
                                <div class="col-12">
                                    <h6 class="border-bottom pb-2">Habilidades</h6>
                                    <div class="row">
                                        <div class="col-md-4">
                                            <div class="mb-3">
                                                <label for="habilidad1" class="form-label">Habilidad 1</label>
                                                <input type="text" class="form-control" id="habilidad1" name="habilidad1">
                                            </div>
                                        </div>
                                        <div class="col-md-4">
                                            <div class="mb-3">
                                                <label for="habilidad2" class="form-label">Habilidad 2</label>
                                                <input type="text" class="form-control" id="habilidad2" name="habilidad2">
                                            </div>
                                        </div>
                                        <div class="col-md-4">
                                            <div class="mb-3">
                                                <label for="habilidadOculta" class="form-label">Habilidad Oculta</label>
                                                <input type="text" class="form-control" id="habilidadOculta" name="habilidadOculta">
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <!-- Información del Entrenador -->
                            <div class="row mb-3">
                                <div class="col-12">
                                    <h6 class="border-bottom pb-2">Información del Entrenador</h6>
                                    <div class="row">
                                        <div class="col-md-6">
                                            <div class="mb-3">
                                                <label for="nombreEntrenador" class="form-label">Nombre del Entrenador *</label>
                                                <input type="text" class="form-control" id="nombreEntrenador" name="nombreEntrenador" required>
                                            </div>
                                        </div>
                                        <div class="col-md-6">
                                            <div class="mb-3">
                                                <label for="emailEntrenador" class="form-label">Email del Entrenador *</label>
                                                <input type="email" class="form-control" id="emailEntrenador" name="emailEntrenador" required>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="row">
                                        <div class="col-md-6">
                                            <div class="mb-3">
                                                <label for="apodo" class="form-label">Apodo del Pokémon</label>
                                                <input type="text" class="form-control" id="apodo" name="apodo">
                                            </div>
                                        </div>
                                        <div class="col-md-6">
                                            <div class="mb-3">
                                                <label for="nivel" class="form-label">Nivel</label>
                                                <input type="number" class="form-control" id="nivel" name="nivel" min="1" max="100">
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <!-- Estado de Captura -->
                            <div class="row mb-3">
                                <div class="col-12">
                                    <h6 class="border-bottom pb-2">Estado de Captura</h6>
                                    <div class="row">
                                        <div class="col-md-6">
                                            <div class="mb-3">
                                                <div class="form-check">
                                                    <input class="form-check-input" type="checkbox" id="esCapturado" name="esCapturado">
                                                    <label class="form-check-label" for="esCapturado">
                                                        ¿Está capturado?
                                                    </label>
                                                </div>
                                            </div>
                                        </div>
                                        <div class="col-md-6">
                                            <div class="mb-3">
                                                <label for="fechaCaptura" class="form-label">Fecha de Captura</label>
                                                <input type="date" class="form-control" id="fechaCaptura" name="fechaCaptura">
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <!-- Observaciones -->
                            <div class="mb-3">
                                <label for="observaciones" class="form-label">Observaciones</label>
                                <textarea class="form-control" id="observaciones" name="observaciones" rows="3"></textarea>
                            </div>
                        </form>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                        <button type="button" class="btn btn-primary" id="savePokemonBtn">Guardar Pokémon</button>
                    </div>
                </div>
            </div>
        </div>

<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.datatables.net/1.13.4/js/jquery.dataTables.min.js"></script>
<script src="https://cdn.datatables.net/1.13.4/js/dataTables.bootstrap5.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.all.min.js"></script>
<script src="js/app.js"></script>
    </body>
</html>