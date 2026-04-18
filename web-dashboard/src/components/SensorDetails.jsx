import React from 'react';

const SensorDetails = ({ sensor, onClose }) => {
  if (!sensor) return null;

  const data = sensor.displayData || sensor.data;
  const type = sensor.type;

  const renderSpecificDetails = () => {
    switch (type) {
      case 'DataLogger':
        return (
          <div className="data-logger-details">
            <div className="points-info">
              <div className="info-badge">High Frequency Accel</div>
              <p>Packet #{data.packetId} containing 80 XYZ points.</p>
            </div>
            <div className="points-grid">
              <div className="grid-header">
                <span>Point</span>
                <span>X</span>
                <span>Y</span>
                <span>Z</span>
              </div>
              <div className="grid-scroll">
                {(data.points || []).map((pt, i) => (
                  <div key={i} className="grid-row">
                    <span className="pt-idx">{i + 1}</span>
                    <span className="pt-val x">{(pt.x / 6.4).toFixed(3)}</span>
                    <span className="pt-val y">{(pt.y / 6.4).toFixed(3)}</span>
                    <span className="pt-val z">{(pt.z / 6.4).toFixed(3)}</span>
                  </div>
                ))}
              </div>
            </div>
          </div>
        );
      case 'SHT40':
        return (
          <div className="sht40-details">
            <div className="stats-grid" style={{ gridTemplateColumns: '1fr 1fr' }}>
              <div className="sensor-card" style={{ border: 'none' }}>
                <div className="sensor-label">Temperature</div>
                <div className="sensor-value" style={{ color: 'var(--accent-secondary)' }}>{data.temperature}°C</div>
              </div>
              <div className="sensor-card" style={{ border: 'none' }}>
                <div className="sensor-label">Humidity</div>
                <div className="sensor-value" style={{ color: 'var(--accent-primary)' }}>{data.humidity}%</div>
              </div>
            </div>
          </div>
        );
      case 'Soil Sensor':
        return (
          <div className="soil-details">
             <div className="stats-grid" style={{ gridTemplateColumns: '1fr 1fr 1fr' }}>
                <div className="sensor-card" style={{ border: 'none' }}>
                  <div className="sensor-label">Moisture</div>
                  <div className="sensor-value" style={{ fontSize: '1.2rem' }}>{data.moisture}%</div>
                </div>
                <div className="sensor-card" style={{ border: 'none' }}>
                  <div className="sensor-label">Nitrogen</div>
                  <div className="sensor-value" style={{ fontSize: '1.2rem' }}>{data.nitrogen} mg/kg</div>
                </div>
                <div className="sensor-card" style={{ border: 'none' }}>
                  <div className="sensor-label">pH</div>
                  <div className="sensor-value" style={{ fontSize: '1.2rem' }}>{data.pH}</div>
                </div>
             </div>
          </div>
        );
      case 'sen66':
        return (
          <div className="sen66-details">
            <div className="stats-grid" style={{ gridTemplateColumns: 'repeat(auto-fill, minmax(130px, 1fr))' }}>
              {['pm1', 'pm25', 'pm4', 'pm10', 'co2'].map(key => (
                <div key={key} className="sensor-card" style={{ border: 'none', padding: '1rem' }}>
                  <div className="sensor-label">{key.toUpperCase()}</div>
                  <div className="sensor-value" style={{ fontSize: '1rem' }}>{data[key]}</div>
                </div>
              ))}
            </div>
          </div>
        );
      default:
        return (
          <div className="raw-json">
            <pre style={{ background: '#000', padding: '1rem', borderRadius: '8px', overflow: 'auto' }}>
              {JSON.stringify(data, null, 2)}
            </pre>
          </div>
        );
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={e => e.stopPropagation()}>
        <header className="modal-header">
          <div>
            <h2>{type} Details</h2>
            <p className="modal-subtitle">Device ID: {data.packetId || data.deviceId || 'Unknown'}</p>
          </div>
          <button className="close-btn" onClick={onClose}>&times;</button>
        </header>
        <div className="modal-body">
          {renderSpecificDetails()}
          
          <div className="action-buttons">
            <button className="btn-primary" onClick={() => alert('Command requested: Get Data')}>Get Data</button>
            <button className="btn-secondary" onClick={() => alert('Command requested: Pause')}>Pause</button>
            <button className="btn-danger" onClick={() => alert('Command requested: Reset')}>Reset</button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default SensorDetails;
