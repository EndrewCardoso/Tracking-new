var exec = require('cordova/exec');

exports.start = function (opts, onLocation, error) {
  exec(function (payload) {
    var data = payload;
    if (typeof payload === 'string') {
      try { data = JSON.parse(payload); } catch (_) {}
    }
    if (typeof onLocation === 'function') onLocation(data);
  }, error, 'Tracking', 'start', [opts || {}]);
};

exports.stop = function (success, error) {
  exec(success, error, 'Tracking', 'stop', []);
};

exports.status = function (success, error) {
  exec(success, error, 'Tracking', 'status', []);
};