import { useState, useEffect } from 'react';
import axios from 'axios';
import SensorChart from './components/SensorChart';
import SensorCard from './components/SensorCard';
import SensorDetails from './components/SensorDetails';
import './App.css';

const SENSOR_CATEGORIES = [
  'All', 'DataLogger', 'SHT40', 'Soil Sensor', 'sen66', 'Lux Sensor', 'TempLogger', 'Ammonia Sensor'
];

function App() {
  const [packets, setPackets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedSensor, setSelectedSensor] = useState(null);
  const [activeCategory, setActiveCategory] = useState('All');
  const [viewMode, setViewMode] = useState('overview'); // 'overview' or 'graph'

  const fetchPackets = async () => {
    try {
      // Current network IP
      const response = await axios.get('http://172.26.78.193:5000/api/packets');
      
      // Transform raw packets into categorized sensor objects
      const categorizedPackets = response.data.map(pkt => {
        let sensorType = 'Unknown';
        // The Android app sends data as { timestamp: Long, data: Map }
        // The backend stores this as the 'data' field of the MongoDB document
        const payload = pkt.data;
        const innerData = payload.data || {};
        
        // Logic to determine sensor type based on payload keys
        if (innerData.points) sensorType = 'DataLogger';
        else if (innerData.temperature && innerData.humidity) sensorType = 'SHT40';
        else if (innerData.nitrogen || innerData.phosphorus) sensorType = 'Soil Sensor';
        else if (innerData.co2 || innerData.pm25) sensorType = 'sen66';
        else if (innerData.lux) sensorType = 'Lux Sensor';
        else if (innerData.ammonia) sensorType = 'Ammonia Sensor';

        return { 
          ...pkt, 
          type: sensorType, 
          displayData: innerData,
          timestamp: pkt.timestamp || payload.timestamp // Prefer MongoDB timestamp
        };
      });

      setPackets(categorizedPackets.reverse()); // Latest first
    } catch (error) {
      console.error("Error fetching packets:", error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchPackets();
    const interval = setInterval(fetchPackets, 5000);
    return () => clearInterval(interval);
  }, []);

  const filteredPackets = activeCategory === 'All' 
    ? packets 
    : packets.filter(p => p.type === activeCategory);

  // Group latest packet for each sensor type to show one card per category
  const latestBySensorType = Array.from(new Map(
    packets.map(p => [p.type, p])
  ).values());

  const filteredLatest = activeCategory === 'All'
    ? latestBySensorType
    : latestBySensorType.filter(p => p.type === activeCategory);

  return (
    <div className="dashboard-wrapper">
      {/* Sidebar Navigation */}
      <aside className="sidebar">
        <div className="sidebar-logo">
          <div className="logo-icon">B</div>
          <span style={{ fontWeight: 800, fontSize: '1.2rem', letterSpacing: '-0.5px' }}>BleSense</span>
        </div>
        
        <nav className="sidebar-nav">
          <div 
            className={`nav-item ${viewMode === 'overview' ? 'active' : ''}`}
            onClick={() => setViewMode('overview')}
          >
            <span>🏠</span> <span>Overview</span>
          </div>
          <div 
            className={`nav-item ${viewMode === 'graph' ? 'active' : ''}`}
            onClick={() => setViewMode('graph')}
          >
            <span>📈</span> <span>Analytics</span>
          </div>
          <div className="nav-item">
            <span>⚙️</span> <span>Settings</span>
          </div>
        </nav>
      </aside>

      {/* Main Content Area */}
      <main className="main-content">
        <header className="top-bar">
          <div>
            <h1 style={{ margin: 0, fontSize: '1.8rem' }}>
              {viewMode === 'overview' ? 'Device Overview' : 'Real-time Analytics'}
            </h1>
            <p style={{ color: 'var(--text-secondary)', marginTop: '4px' }}>
              {packets.length} total packets received
            </p>
          </div>
          <div className="status-badge">
            <div className="pulse"></div>
            SYSTEM LIVE
          </div>
        </header>

        {/* Category Filter Bar */}
        <div className="filter-bar">
          {SENSOR_CATEGORIES.map(cat => (
            <button 
              key={cat}
              className={`filter-btn ${activeCategory === cat ? 'active' : ''}`}
              onClick={() => setActiveCategory(cat)}
            >
              {cat}
            </button>
          ))}
        </div>

        {loading ? (
          <div className="loading-state">Syncing with sensor network...</div>
        ) : packets.length === 0 ? (
          <div className="empty-state">
            <h3>No Devices Found</h3>
            <p>Start your Android App to begin logging sensor data.</p>
          </div>
        ) : (
          <>
            {viewMode === 'overview' ? (
              <div className="stats-grid">
                {filteredLatest.map(p => (
                  <SensorCard 
                    key={p._id}
                    type={p.type}
                    data={p.displayData}
                    lastUpdate={p.timestamp}
                    onClick={() => setSelectedSensor(p)}
                  />
                ))}
              </div>
            ) : (
              <div className="chart-card">
                <h2>Sensor Stream Analysis</h2>
                <SensorChart data={filteredPackets} />
              </div>
            )}

            {/* Data Feed Table */}
            <section className="data-section">
              <div className="section-header">
                <h3 style={{ margin: 0 }}>Recent Activities</h3>
                <span className="helper-text">{filteredPackets.length} entries shown</span>
              </div>
              <div className="table-container" style={{ maxHeight: '500px' }}>
                <table className="custom-table">
                  <thead>
                    <tr>
                      <th>TIMESTAMP</th>
                      <th>SENSOR</th>
                      <th>ID</th>
                      <th>PRIMARY READING</th>
                      <th>ACTION</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredPackets.slice(0, 50).map(pkt => (
                      <tr key={pkt._id}>
                        <td>{new Date(pkt.timestamp).toLocaleTimeString()}</td>
                        <td>
                          <span style={{ 
                            background: 'rgba(255,255,255,0.05)', 
                            padding: '4px 10px', 
                            borderRadius: '6px',
                            fontSize: '0.8rem',
                            fontWeight: 600
                          }}>
                            {pkt.type}
                          </span>
                        </td>
                        <td style={{ fontFamily: 'monospace', color: 'var(--accent-purple)' }}>
                          {pkt.displayData?.packetId || pkt.displayData?.deviceId || '-'}
                        </td>
                        <td>
                          {pkt.type === 'SHT40' ? `${pkt.displayData?.temperature}°C / ${pkt.displayData?.humidity}%` : 
                           pkt.type === 'DataLogger' ? `Packet #${pkt.displayData?.lastPacketId}` :
                           pkt.type === 'sen66' ? `CO2: ${pkt.displayData?.co2}` : 'Data Received'}
                        </td>
                        <td>
                          <button 
                            className="packet-id-link"
                            onClick={() => setSelectedSensor(pkt)}
                          >
                            Details
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </section>
          </>
        )}
      </main>

      {/* Detail Modal Overlay */}
      {selectedSensor && (
        <SensorDetails 
          sensor={selectedSensor} 
          onClose={() => setSelectedSensor(null)} 
        />
      )}
    </div>
  );
}

export default App;
