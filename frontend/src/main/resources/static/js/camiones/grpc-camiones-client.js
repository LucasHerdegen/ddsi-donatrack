/**
 * Cliente gRPC-Web binario (application/grpc-web+proto) sobre Protobuf (proto3)
 * para seguimiento de camiones en tiempo real a traves de API Gateway + Eureka.
 *
 * Responsabilidad estrictamente de presentacion en memoria: no almacena ni persiste
 * coordenadas en el navegador; unicamente notifica callbacks de vista (Leaflet).
 */
(function (global) {
  'use strict';

  var SERVICE_PATH = '/com.donatrack.logistica.grpc.CamionTrackingService';
  var METHOD_SEGUIR_CAMIONES = SERVICE_PATH + '/SeguirCamiones';
  var METHOD_ULTIMA_UBICACION = SERVICE_PATH + '/ObtenerUltimaUbicacion';
  var METHOD_DASHBOARD = SERVICE_PATH + '/ObtenerDashboardUbicaciones';

  var textEncoder = new TextEncoder();
  var textDecoder = new TextDecoder('utf-8');

  function resolverGatewayBaseUrl() {
    if (global.DONATRACK_GATEWAY_URL && typeof global.DONATRACK_GATEWAY_URL === 'string') {
      return global.DONATRACK_GATEWAY_URL.replace(/\/+$/, '');
    }
    var loc = global.location || { protocol: 'http:', hostname: 'localhost' };
    var proto = loc.protocol === 'https:' ? 'https:' : 'http:';
    var host = loc.hostname || 'localhost';
    return proto + '//' + host + ':8086';
  }

  function normalizarPatente(patente) {
    if (!patente || typeof patente !== 'string') {
      return '';
    }
    return patente.replace(/[\s-]+/g, '').toUpperCase();
  }

  function esCoordenadaValida(coord) {
    if (!coord || typeof coord !== 'object') {
      return false;
    }
    var lat = coord.latitud;
    var lng = coord.longitud;
    return typeof lat === 'number'
        && typeof lng === 'number'
        && Number.isFinite(lat)
        && Number.isFinite(lng)
        && lat >= -90.0 && lat <= 90.0
        && lng >= -180.0 && lng <= 180.0;
  }

  function escribirVarint(valor, salida) {
    var v = valor >>> 0;
    while (v > 0x7f) {
      salida.push((v & 0x7f) | 0x80);
      v = v >>> 7;
    }
    salida.push(v & 0x7f);
  }

  function codificarRequestConCamionId(camionId) {
    if (!camionId || typeof camionId !== 'string' || camionId.trim() === '') {
      return new Uint8Array(0);
    }
    var strBytes = textEncoder.encode(camionId.trim());
    var header = [0x0a];
    escribirVarint(strBytes.length, header);
    var resultado = new Uint8Array(header.length + strBytes.length);
    resultado.set(header, 0);
    resultado.set(strBytes, header.length);
    return resultado;
  }

  function empaquetarFrameGrpcWeb(protoBytes) {
    var payload = protoBytes || new Uint8Array(0);
    var len = payload.length;
    var frame = new Uint8Array(5 + len);
    frame[0] = 0x00;
    frame[1] = (len >>> 24) & 0xff;
    frame[2] = (len >>> 16) & 0xff;
    frame[3] = (len >>> 8) & 0xff;
    frame[4] = len & 0xff;
    frame.set(payload, 5);
    return frame;
  }

  function leerVarint(bytes, offset) {
    var resultado = 0;
    var shift = 0;
    var pos = offset;
    while (pos < bytes.length) {
      var b = bytes[pos++];
      resultado += (b & 0x7f) * Math.pow(2, shift);
      if ((b & 0x80) === 0) {
        return { value: resultado, nextOffset: pos };
      }
      shift += 7;
      if (shift > 53) {
        throw new Error('Varint Protobuf invalido');
      }
    }
    throw new Error('Varint Protobuf truncado');
  }

  function decodificarCoordenadaCamionResponse(bytes) {
    var msg = {
      camionId: '',
      latitud: 0.0,
      longitud: 0.0,
      patente: '',
      timestamp: ''
    };
    var pos = 0;
    var end = bytes.length;

    while (pos < end) {
      var tagInfo = leerVarint(bytes, pos);
      pos = tagInfo.nextOffset;
      var fieldNumber = tagInfo.value >>> 3;
      var wireType = tagInfo.value & 0x07;

      if (wireType === 0) {
        var skippedVarint = leerVarint(bytes, pos);
        pos = skippedVarint.nextOffset;
      } else if (wireType === 1) {
        if (pos + 8 > end) {
          throw new Error('Campo 64-bit truncado en Protobuf');
        }
        var view = new DataView(bytes.buffer, bytes.byteOffset + pos, 8);
        var val = view.getFloat64(0, true);
        pos += 8;
        if (fieldNumber === 2) {
          msg.latitud = val;
        } else if (fieldNumber === 3) {
          msg.longitud = val;
        }
      } else if (wireType === 2) {
        var lenInfo = leerVarint(bytes, pos);
        pos = lenInfo.nextOffset;
        var len = lenInfo.value;
        if (pos + len > end) {
          throw new Error('Campo length-delimited truncado en Protobuf');
        }
        var slice = bytes.subarray(pos, pos + len);
        pos += len;
        if (fieldNumber === 1) {
          msg.camionId = textDecoder.decode(slice);
        } else if (fieldNumber === 4) {
          msg.patente = textDecoder.decode(slice);
        } else if (fieldNumber === 5) {
          msg.timestamp = textDecoder.decode(slice);
        }
      } else if (wireType === 5) {
        if (pos + 4 > end) {
          throw new Error('Campo 32-bit truncado en Protobuf');
        }
        pos += 4;
      } else {
        throw new Error('Wire type Protobuf desconocido: ' + wireType);
      }
    }
    return msg;
  }

  function decodificarDashboardResponse(bytes) {
    var ubicaciones = [];
    var pos = 0;
    var end = bytes.length;

    while (pos < end) {
      var tagInfo = leerVarint(bytes, pos);
      pos = tagInfo.nextOffset;
      var fieldNumber = tagInfo.value >>> 3;
      var wireType = tagInfo.value & 0x07;

      if (wireType === 2) {
        var lenInfo = leerVarint(bytes, pos);
        pos = lenInfo.nextOffset;
        var len = lenInfo.value;
        if (pos + len > end) {
          throw new Error('Submensaje DashboardResponse truncado');
        }
        var subBytes = bytes.subarray(pos, pos + len);
        pos += len;
        if (fieldNumber === 1) {
          var coord = decodificarCoordenadaCamionResponse(subBytes);
          if (esCoordenadaValida(coord)) {
            ubicaciones.push(coord);
          }
        }
      } else if (wireType === 0) {
        pos = leerVarint(bytes, pos).nextOffset;
      } else if (wireType === 1) {
        pos += 8;
      } else if (wireType === 5) {
        pos += 4;
      } else {
        break;
      }
    }
    return ubicaciones;
  }

  function parsearTrailersGrpcWeb(bytes) {
    var texto = textDecoder.decode(bytes);
    var trailers = {};
    texto.split(/\r?\n/).forEach(function (linea) {
      var idx = linea.indexOf(':');
      if (idx > 0) {
        var clave = linea.substring(0, idx).trim().toLowerCase();
        var valor = linea.substring(idx + 1).trim();
        trailers[clave] = valor;
      }
    });
    return trailers;
  }

  function concatenarBuffers(a, b) {
    if (!a || a.length === 0) {
      return b;
    }
    if (!b || b.length === 0) {
      return a;
    }
    var combinado = new Uint8Array(a.length + b.length);
    combinado.set(a, 0);
    combinado.set(b, a.length);
    return combinado;
  }

  function calcularBackoffMs(intentos) {
    var segundos = Math.min(Math.pow(2, intentos), 30);
    return segundos * 1000;
  }

  /**
   * Consulta unaria gRPC-Web a ObtenerDashboardUbicaciones a traves del API Gateway.
   */
  function obtenerDashboardUbicaciones(opciones) {
    var opts = opciones || {};
    var url = (opts.gatewayUrl || resolverGatewayBaseUrl()) + METHOD_DASHBOARD;
    var body = empaquetarFrameGrpcWeb(new Uint8Array(0));

    return fetch(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/grpc-web+proto',
        'Accept': 'application/grpc-web+proto',
        'X-Grpc-Web': '1'
      },
      body: body
    }).then(function (resp) {
      if (!resp.ok) {
        throw new Error('HTTP ' + resp.status + ' en ObtenerDashboardUbicaciones');
      }
      var headerStatus = resp.headers.get('grpc-status');
      if (headerStatus && headerStatus !== '0') {
        throw new Error('gRPC status ' + headerStatus);
      }
      return resp.arrayBuffer();
    }).then(function (arrayBuffer) {
      var buffer = new Uint8Array(arrayBuffer);
      var pos = 0;
      var resultado = [];
      while (pos + 5 <= buffer.length) {
        var flag = buffer[pos];
        var len = ((buffer[pos + 1] << 24) >>> 0)
            + (buffer[pos + 2] << 16)
            + (buffer[pos + 3] << 8)
            + buffer[pos + 4];
        if (pos + 5 + len > buffer.length) {
          break;
        }
        var payload = buffer.subarray(pos + 5, pos + 5 + len);
        pos += 5 + len;
        if ((flag & 0x80) === 0x80) {
          var trailers = parsearTrailersGrpcWeb(payload);
          if (trailers['grpc-status'] && trailers['grpc-status'] !== '0') {
            throw new Error('gRPC trailer status ' + trailers['grpc-status']);
          }
        } else {
          resultado = resultado.concat(decodificarDashboardResponse(payload));
        }
      }
      return resultado;
    });
  }

  /**
   * Suscripcion gRPC-Web Server Streaming a SeguirCamiones a traves del API Gateway.
   * Reconecta automaticamente con exponential backoff y libera la conexion al cerrar la vista.
   */
  function seguirCamiones(opciones) {
    var opts = opciones || {};
    var camionId = opts.camionId || '';
    var onUpdate = typeof opts.onUpdate === 'function' ? opts.onUpdate : function () {};
    var onStatusChange = typeof opts.onStatusChange === 'function' ? opts.onStatusChange : function () {};
    var gatewayBase = opts.gatewayUrl || resolverGatewayBaseUrl();

    var cancelado = false;
    var abortController = null;
    var reconnectTimer = null;
    var reintentos = 0;

    function programarReconexion() {
      if (cancelado) {
        return;
      }
      var esperaMs = calcularBackoffMs(reintentos);
      reintentos += 1;
      onStatusChange('reconnecting', { delayMs: esperaMs, attempt: reintentos });
      reconnectTimer = setTimeout(function () {
        iniciarStream();
      }, esperaMs);
    }

    function iniciarStream() {
      if (cancelado) {
        return;
      }
      abortController = new AbortController();
      var protoReq = codificarRequestConCamionId(camionId);
      var body = empaquetarFrameGrpcWeb(protoReq);
      var url = gatewayBase + METHOD_SEGUIR_CAMIONES;

      onStatusChange('connecting', { url: url });

      fetch(url, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/grpc-web+proto',
          'Accept': 'application/grpc-web+proto',
          'X-Grpc-Web': '1'
        },
        body: body,
        signal: abortController.signal
      }).then(function (response) {
        if (!response.ok || !response.body) {
          throw new Error('Respuesta gRPC-Web invalida: HTTP ' + response.status);
        }
        var initialGrpcStatus = response.headers.get('grpc-status');
        if (initialGrpcStatus && initialGrpcStatus !== '0') {
          throw new Error('gRPC status inicial ' + initialGrpcStatus);
        }

        reintentos = 0;
        onStatusChange('connected', { url: url });

        var reader = response.body.getReader();
        var pendiente = new Uint8Array(0);

        function procesarChunks() {
          return reader.read().then(function (chunkResult) {
            if (cancelado) {
              return;
            }
            if (chunkResult.done) {
              programarReconexion();
              return;
            }

            if (chunkResult.value && chunkResult.value.length > 0) {
              pendiente = concatenarBuffers(pendiente, chunkResult.value);

              while (pendiente.length >= 5) {
                var flag = pendiente[0];
                var frameLen = ((pendiente[1] << 24) >>> 0)
                    + (pendiente[2] << 16)
                    + (pendiente[3] << 8)
                    + pendiente[4];

                if (pendiente.length < 5 + frameLen) {
                  break;
                }

                var framePayload = pendiente.subarray(5, 5 + frameLen);
                pendiente = pendiente.subarray(5 + frameLen);

                if ((flag & 0x80) === 0x80) {
                  var trailers = parsearTrailersGrpcWeb(framePayload);
                  if (trailers['grpc-status'] && trailers['grpc-status'] !== '0') {
                    throw new Error('Stream finalizado con grpc-status ' + trailers['grpc-status']);
                  }
                } else {
                  try {
                    var coord = decodificarCoordenadaCamionResponse(framePayload);
                    if (esCoordenadaValida(coord)) {
                      onUpdate(coord);
                    }
                  } catch (decodeErr) {
                    console.warn('Frame Protobuf corrupto descartado:', decodeErr);
                  }
                }
              }
            }

            return procesarChunks();
          });
        }

        return procesarChunks();
      }).catch(function (err) {
        if (cancelado || (err && err.name === 'AbortError')) {
          return;
        }
        programarReconexion();
      });
    }

    function detener() {
      cancelado = true;
      if (reconnectTimer) {
        clearTimeout(reconnectTimer);
        reconnectTimer = null;
      }
      if (abortController) {
        try {
          abortController.abort();
        } catch (e) {
          // ignorar
        }
        abortController = null;
      }
      onStatusChange('closed', {});
    }

    if (global.addEventListener) {
      global.addEventListener('pagehide', detener);
      global.addEventListener('beforeunload', detener);
    }

    iniciarStream();

    return {
      cancel: detener
    };
  }

  global.DonaTrackGrpcCamiones = {
    seguirCamiones: seguirCamiones,
    obtenerDashboardUbicaciones: obtenerDashboardUbicaciones,
    normalizarPatente: normalizarPatente,
    esCoordenadaValida: esCoordenadaValida,
    decodificarCoordenadaCamionResponse: decodificarCoordenadaCamionResponse,
    empaquetarFrameGrpcWeb: empaquetarFrameGrpcWeb
  };
})(typeof window !== 'undefined' ? window : this);

