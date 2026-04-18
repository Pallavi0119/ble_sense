const mongoose = require('mongoose');

const sensorDataSchema = new mongoose.Schema({
  timestamp: {
    type: Date,
    default: Date.now,
    index: true // Indexing by timestamp for faster querying
  },
  data: {
    type: mongoose.Schema.Types.Mixed, // Allows us to store any arbitrary JSON payload
    required: true
  }
});

module.exports = mongoose.model('SensorData', sensorDataSchema);
