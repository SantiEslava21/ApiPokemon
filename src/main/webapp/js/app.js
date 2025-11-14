// Configuración global
const API_BASE_URL = window.location.origin + '/PokemonApi/pokemon';

// Inicialización cuando el documento está listo
$(document).ready(function() {
    initializeDataTable();
    loadPokemonRecords();
    setupEventListeners();
});

// Configuración de DataTables
function initializeDataTable() {
    $('#pokemonTable').DataTable({
        language: {
            "decimal": "",
            "emptyTable": "No hay datos disponibles en la tabla",
            "info": "Mostrando _START_ a _END_ de _TOTAL_ registros",
            "infoEmpty": "Mostrando 0 a 0 de 0 registros",
            "infoFiltered": "(filtrado de _MAX_ registros totales)",
            "infoPostFix": "",
            "thousands": ",",
            "lengthMenu": "Mostrar _MENU_ registros",
            "loadingRecords": "Cargando...",
            "processing": "Procesando...",
            "search": "Buscar:",
            "zeroRecords": "No se encontraron registros coincidentes",
            "paginate": {
                "first": "Primero",
                "last": "Último",
                "next": "Siguiente",
                "previous": "Anterior"
            }
        },
        order: [[0, 'desc']],
        responsive: true,
        autoWidth: false,
        pageLength: 10
    });
}

// Configuración de event listeners
function setupEventListeners() {
    $('#searchBtn').click(handleSearch);
    $('#searchInput').keypress(function(e) {
        if (e.which === 13) handleSearch();
    });
    $('#clearSearchBtn').click(loadPokemonRecords);
    $('#searchPokemonBtn').click(searchExternalPokemon);
    $('#pokemonSearch').keypress(function(e) {
        if (e.which === 13) searchExternalPokemon();
    });
    $('#savePokemonBtn').click(savePokemonRecord);
    $('#pokemonModal').on('hidden.bs.modal', clearForm);
}

// Cargar todos los registros
function loadPokemonRecords() {
    showLoading('Cargando registros...');
    
    $.ajax({
        url: API_BASE_URL + '?action=getAll',
        type: 'GET',
        success: function(response) {
            Swal.close();
            if (response.success) {
                populateTable(response.data);
            } else {
                showError('Error al cargar registros: ' + response.message);
            }
        },
        error: function(xhr, status, error) {
            Swal.close();
            showError('Error de conexión: ' + error);
        }
    });
}

// Manejar búsqueda
function handleSearch() {
    const query = $('#searchInput').val().trim();
    if (query === '') {
        loadPokemonRecords();
        return;
    }

    showLoading('Buscando...');
    
    $.ajax({
        url: API_BASE_URL + '?action=search&query=' + encodeURIComponent(query),
        type: 'GET',
        success: function(response) {
            Swal.close();
            if (response.success) {
                populateTable(response.data);
            } else {
                showError('Error en búsqueda: ' + response.message);
            }
        },
        error: function(xhr, status, error) {
            Swal.close();
            showError('Error de conexión: ' + error);
        }
    });
}

// Buscar Pokémon en la API externa
function searchExternalPokemon() {
    const searchTerm = $('#pokemonSearch').val().trim();
    if (searchTerm === '') {
        showWarning('Por favor ingresa un nombre o ID de Pokémon');
        return;
    }

    showLoading('Buscando en PokéAPI...');
    
    $.ajax({
        url: API_BASE_URL + '?action=getExternal&param=' + encodeURIComponent(searchTerm),
        type: 'GET',
        success: function(response) {
            Swal.close();
            if (response.success) {
                fillFormWithPokemonData(response.data);
                showPokemonDataCard(response.data);
            } else {
                showError('Error: ' + response.message);
            }
        },
        error: function(xhr, status, error) {
            Swal.close();
            showError('Error de conexión: ' + error);
        }
    });
}

// Llenar formulario con datos del Pokémon
function fillFormWithPokemonData(pokemonData) {
    $('#nombre').val(capitalizeFirstLetter(pokemonData.name));
    $('#pokemonId').val(pokemonData.id);
    $('#tipo1').val(capitalizeFirstLetter(pokemonData.type1));
    $('#tipo2').val(pokemonData.type2 ? capitalizeFirstLetter(pokemonData.type2) : '');
    $('#altura').val(pokemonData.height);
    $('#peso').val(pokemonData.weight);
    $('#habilidad1').val(pokemonData.ability1 ? capitalizeFirstLetter(pokemonData.ability1) : '');
    $('#habilidad2').val(pokemonData.ability2 ? capitalizeFirstLetter(pokemonData.ability2) : '');
    $('#habilidadOculta').val(pokemonData.hiddenAbility ? capitalizeFirstLetter(pokemonData.hiddenAbility) : '');
    $('#hp').val(pokemonData.hp);
    $('#ataque').val(pokemonData.attack);
    $('#defensa').val(pokemonData.defense);
    $('#ataqueEspecial').val(pokemonData.specialAttack);
    $('#defensaEspecial').val(pokemonData.specialDefense);
    $('#velocidad').val(pokemonData.speed);
    $('#spriteUrl').val(pokemonData.sprite);
    
    if (pokemonData.sprite) {
        $('#spritePreview').attr('src', pokemonData.sprite).show();
    }
}

// Mostrar tarjeta con datos del Pokémon
function showPokemonDataCard(pokemonData) {
    const content = `
        <div class="row">
            <div class="col-md-3 text-center">
                <img src="${pokemonData.sprite}" alt="${pokemonData.name}" class="sprite-img">
                <h4 class="mt-2">${capitalizeFirstLetter(pokemonData.name)}</h4>
                <div class="mt-2">
                    ${pokemonData.type1 ? `<span class="badge bg-primary type-badge">${capitalizeFirstLetter(pokemonData.type1)}</span>` : ''}
                    ${pokemonData.type2 ? `<span class="badge bg-secondary type-badge">${capitalizeFirstLetter(pokemonData.type2)}</span>` : ''}
                </div>
            </div>
            <div class="col-md-9">
                <div class="row">
                    <div class="col-md-6">
                        <h6>Características</h6>
                        <p><strong>Altura:</strong> ${pokemonData.height} m</p>
                        <p><strong>Peso:</strong> ${pokemonData.weight} kg</p>
                        <p><strong>ID:</strong> #${pokemonData.id}</p>
                    </div>
                    <div class="col-md-6">
                        <h6>Habilidades</h6>
                        ${pokemonData.ability1 ? `<p><strong>Habilidad 1:</strong> ${capitalizeFirstLetter(pokemonData.ability1)}</p>` : ''}
                        ${pokemonData.ability2 ? `<p><strong>Habilidad 2:</strong> ${capitalizeFirstLetter(pokemonData.ability2)}</p>` : ''}
                        ${pokemonData.hiddenAbility ? `<p><strong>Habilidad Oculta:</strong> ${capitalizeFirstLetter(pokemonData.hiddenAbility)}</p>` : ''}
                    </div>
                </div>
            </div>
        </div>
    `;
    
    $('#pokemonDataContent').html(content);
    $('#pokemonDataCard').removeClass('d-none');
}

// Guardar registro de Pokémon
function savePokemonRecord() {
    const formData = getFormData();
    
    console.log('💾 Datos a guardar:', formData);
    
    if (!validateForm(formData)) {
        return;
    }

    showLoading(formData.id ? 'Actualizando Pokémon...' : 'Guardando Pokémon...');
    
    const url = formData.id ? 
        API_BASE_URL + '?action=update&id=' + formData.id : 
        API_BASE_URL + '?action=create';
    
    $.ajax({
        url: url,
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(formData),
        success: function(response) {
            Swal.close();
            console.log('📥 Respuesta:', response);
            
            if (response.success) {
                showSuccess(response.message);
                $('#pokemonModal').modal('hide');
                loadPokemonRecords();
            } else {
                showError('Error: ' + response.message);
            }
        },
        error: function(xhr, status, error) {
            Swal.close();
            showError('Error de conexión: ' + error);
        }
    });
}

// Obtener datos del formulario - SOLO CAMPOS EDITABLES PARA UPDATE
function getFormData() {
    const isEdit = $('#recordId').val() !== '';
    
    const formData = {
        id: $('#recordId').val() || null,
        nombreEntrenador: $('#nombreEntrenador').val(),
        emailEntrenador: $('#emailEntrenador').val(),
        apodo: $('#apodo').val(),
        nivel: $('#nivel').val() ? parseInt($('#nivel').val()) : 1,
        esCapturado: $('#esCapturado').is(':checked'),
        observaciones: $('#observaciones').val()
    };
    
    // Solo para fecha si está marcado como capturado
    if (formData.esCapturado && $('#fechaCaptura').val()) {
        formData.fechaCaptura = $('#fechaCaptura').val();
    }
    
    // Solo para NUEVOS registros, agregar todos los campos
    if (!isEdit) {
        formData.nombre = $('#nombre').val();
        formData.pokemonId = $('#pokemonId').val() ? parseInt($('#pokemonId').val()) : null;
        formData.tipo1 = $('#tipo1').val();
        formData.tipo2 = $('#tipo2').val();
        formData.altura = $('#altura').val() ? parseFloat($('#altura').val()) : null;
        formData.peso = $('#peso').val() ? parseFloat($('#peso').val()) : null;
        formData.habilidad1 = $('#habilidad1').val();
        formData.habilidad2 = $('#habilidad2').val();
        formData.habilidadOculta = $('#habilidadOculta').val();
        formData.hp = $('#hp').val() ? parseInt($('#hp').val()) : null;
        formData.ataque = $('#ataque').val() ? parseInt($('#ataque').val()) : null;
        formData.defensa = $('#defensa').val() ? parseInt($('#defensa').val()) : null;
        formData.ataqueEspecial = $('#ataqueEspecial').val() ? parseInt($('#ataqueEspecial').val()) : null;
        formData.defensaEspecial = $('#defensaEspecial').val() ? parseInt($('#defensaEspecial').val()) : null;
        formData.velocidad = $('#velocidad').val() ? parseInt($('#velocidad').val()) : null;
        formData.spriteUrl = $('#spriteUrl').val();
        
        // Código único para nuevo registro
        formData.codigoRegistro = 'POKE-' + Date.now() + '-' + Math.random().toString(36).substr(2, 5);
    }
    
    console.log('📤 Datos a enviar (' + (isEdit ? 'EDITAR' : 'CREAR') + '):', formData);
    return formData;
}

// Validar formulario - CORREGIDO
function validateForm(formData) {
    const isEdit = formData.id !== null;
    
    console.log('🔍 Validando formulario (es edición: ' + isEdit + ')');
    
    // Para NUEVOS registros, validar campos de Pokémon
    if (!isEdit) {
        if (!formData.nombre || formData.nombre.trim() === '') {
            showWarning('El nombre del Pokémon es requerido');
            return false;
        }
    }
    
    // Validaciones que aplican para AMBOS (crear y editar)
    if (!formData.nombreEntrenador || formData.nombreEntrenador.trim() === '') {
        showWarning('El nombre del entrenador es requerido');
        return false;
    }
    
    if (!formData.emailEntrenador || formData.emailEntrenador.trim() === '') {
        showWarning('El email del entrenador es requerido');
        return false;
    }
    
    if (formData.emailEntrenador && !isValidEmail(formData.emailEntrenador)) {
        showWarning('Por favor ingresa un email válido');
        return false;
    }
    
    console.log('✅ Validación exitosa');
    return true;
}

// Validar email
function isValidEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

// Editar Pokémon
function editPokemon(id) {
    showLoading('Cargando datos...');
    
    $.ajax({
        url: API_BASE_URL + '?action=getById&id=' + id,
        type: 'GET',
        success: function(response) {
            Swal.close();
            if (response.success) {
                fillFormForEdit(response.data);
                $('#pokemonModal').modal('show');
            } else {
                showError('Error al cargar datos: ' + response.message);
            }
        },
        error: function(xhr, status, error) {
            Swal.close();
            showError('Error de conexión: ' + error);
        }
    });
}

// Llenar formulario para edición
function fillFormForEdit(record) {
    $('#recordId').val(record.id);
    $('#nombre').val(record.nombre);
    $('#pokemonId').val(record.pokemonId);
    $('#tipo1').val(record.tipo1);
    $('#tipo2').val(record.tipo2);
    $('#altura').val(record.altura);
    $('#peso').val(record.peso);
    $('#habilidad1').val(record.habilidad1);
    $('#habilidad2').val(record.habilidad2);
    $('#habilidadOculta').val(record.habilidadOculta);
    $('#hp').val(record.hp);
    $('#ataque').val(record.ataque);
    $('#defensa').val(record.defensa);
    $('#ataqueEspecial').val(record.ataqueEspecial);
    $('#defensaEspecial').val(record.defensaEspecial);
    $('#velocidad').val(record.velocidad);
    $('#spriteUrl').val(record.spriteUrl);
    $('#nombreEntrenador').val(record.nombreEntrenador);
    $('#emailEntrenador').val(record.emailEntrenador);
    $('#apodo').val(record.apodo);
    $('#nivel').val(record.nivel);
    $('#esCapturado').prop('checked', record.esCapturado);
    $('#fechaCaptura').val(record.fechaCaptura);
    $('#observaciones').val(record.observaciones);
    
    if (record.spriteUrl) {
        $('#spritePreview').attr('src', record.spriteUrl).show();
    }
    
    $('#pokemonModalLabel').text('Editar Pokémon');
}

// Eliminar Pokémon
function deletePokemon(id, nombre) {
    Swal.fire({
        title: '¿Estás seguro?',
        text: `Vas a eliminar el Pokémon "${nombre}". Esta acción no se puede deshacer.`,
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Sí, eliminar',
        cancelButtonText: 'Cancelar'
    }).then((result) => {
        if (result.isConfirmed) {
            performDelete(id);
        }
    });
}

// Realizar eliminación
function performDelete(id) {
    showLoading('Eliminando...');
    
    $.ajax({
        url: API_BASE_URL + '?id=' + id,
        type: 'DELETE',
        success: function(response) {
            Swal.close();
            if (response.success) {
                showSuccess(response.message);
                loadPokemonRecords();
            } else {
                showError('Error: ' + response.message);
            }
        },
        error: function(xhr, status, error) {
            Swal.close();
            showError('Error de conexión: ' + error);
        }
    });
}

// Poblar tabla con datos
function populateTable(data) {
    const table = $('#pokemonTable').DataTable();
    table.clear();
    
    data.forEach(record => {
        const tipos = [];
        if (record.tipo1) tipos.push(`<span class="badge bg-primary">${record.tipo1}</span>`);
        if (record.tipo2) tipos.push(`<span class="badge bg-secondary">${record.tipo2}</span>`);
        
        const capturado = record.esCapturado ? 
            '<span class="badge bg-success">Sí</span>' : 
            '<span class="badge bg-secondary">No</span>';
        
        const fechaRegistro = new Date(record.fechaRegistro).toLocaleDateString('es-ES');
        
        table.row.add([
            record.id,
            `<strong>${record.nombre}</strong>${record.apodo ? `<br><small class="text-muted">"${record.apodo}"</small>` : ''}`,
            tipos.join(' '),
            `${record.nombreEntrenador}<br><small class="text-muted">${record.emailEntrenador}</small>`,
            record.apodo || '-',
            record.nivel || '-',
            capturado,
            fechaRegistro,
            `
                <div class="btn-group btn-group-sm">
                    <button class="btn btn-outline-primary" onclick="editPokemon(${record.id})" title="Editar">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn btn-outline-danger" onclick="deletePokemon(${record.id}, '${record.nombre}')" title="Eliminar">
                        <i class="fas fa-trash"></i>
                    </button>
                </div>
            `
        ]);
    });
    
    table.draw();
}

// Limpiar formulario
function clearForm() {
    $('#pokemonForm')[0].reset();
    $('#recordId').val('');
    $('#spritePreview').hide();
    $('#pokemonModalLabel').text('Registrar Pokémon');
    $('#pokemonDataCard').addClass('d-none');
}

// Utilidades
function capitalizeFirstLetter(string) {
    return string ? string.charAt(0).toUpperCase() + string.slice(1) : '';
}

// Alertas
function showLoading(message) {
    Swal.fire({
        title: message,
        allowOutsideClick: false,
        didOpen: () => {
            Swal.showLoading();
        }
    });
}

function showSuccess(message) {
    Swal.fire({
        icon: 'success',
        title: '¡Éxito!',
        text: message,
        timer: 3000
    });
}

function showError(message) {
    Swal.fire({
        icon: 'error',
        title: 'Error',
        text: message
    });
}

function showWarning(message) {
    Swal.fire({
        icon: 'warning',
        title: 'Advertencia',
        text: message
    });
}