const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 5000;

// Middleware
app.use(cors());
app.use(express.json());

// In-memory fallback if MongoDB isn't installed locally
let isMongoConnected = false;
let inMemoryPackets = [];

const mongoURI = process.env.MONGODB_URI || 'mongodb://localhost:27017/blesense';
mongoose.connect(mongoURI)
  .then(() => {
    console.log('MongoDB connected successfully');
    isMongoConnected = true;
  })
  .catch(err => {
    console.warn('⚠️ MongoDB connection error. Falling back to in-memory temporary storage since MongoDB Community Server is not installed or running.', err.message);
    isMongoConnected = false;
  });

// Sensor Data Model inside the same file for portability, or require it
const SensorData = require('./models/SensorData');

// Routes
app.get('/', (req, res) => {
  res.send('<h1>BleSense API is running</h1><p>Check <a href="/api/health">/api/health</a> or <a href="/api/packets">/api/packets</a></p>');
});

app.get('/api/health', (req, res) => {
  res.status(200).json({ status: 'OK', message: 'Backend is running' });
});

// GET all sensor data packets (for the dashboard)
// We might want to limit this or add pagination later to avoid overwhelming the frontend
app.get('/api/packets', async (req, res) => {
  try {
    if (isMongoConnected) {
      const packets = await SensorData.find().sort({ timestamp: -1 }).limit(100);
      res.status(200).json(packets);
    } else {
      res.status(200).json(inMemoryPackets.slice(-100).reverse());
    }
  } catch (error) {
    console.error('Error fetching packets:', error);
    res.status(500).json({ error: 'Failed to fetch packets' });
  }
});

// POST new sensor data packet (from the Android App)
app.post('/api/packets', async (req, res) => {
  try {
    // The Android app will send the payload in req.body
    const timestamp = req.body.timestamp ? new Date(req.body.timestamp) : new Date();

    if (isMongoConnected) {
      const packet = new SensorData({
        data: req.body,
        timestamp: timestamp
      });
      await packet.save();
      res.status(201).json({ message: 'Packet received and saved', id: packet._id });
    } else {
      const newPacket = {
        _id: Date.now().toString(),
        data: req.body,
        timestamp: timestamp
      };
      inMemoryPackets.push(newPacket);
      // Keep only last 200 packets to prevent memory leak
      if (inMemoryPackets.length > 200) inMemoryPackets.shift(); 
      res.status(201).json({ message: 'Packet received and saved (In-Memory)', id: newPacket._id });
    }
  } catch (error) {
    console.error('Error saving packet:', error);
    res.status(500).json({ error: 'Failed to save packet' });
  }
});

// Start server
app.listen(PORT, () => {
  console.log(`Server is listening on port ${PORT}`);
});
