const mysql = require('mysql2/promise');
const fs = require('fs');

async function init() {
  let conn;
  try {
    conn = await mysql.createConnection({
      host: 'localhost',
      port: 3307,
      user: 'root',
      password: 'root123'
    });
    
    // Create database
    await conn.query('DROP DATABASE IF EXISTS city_delivery');
    await conn.query('CREATE DATABASE city_delivery CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci');
    await conn.query('USE city_delivery');
    
    // Read and execute schema
    const sql = fs.readFileSync('d:/CityDeliverySystem/backend/src/main/resources/schema.sql', 'utf8');
    const statements = sql.split(';').filter(s => s.trim());
    for (const stmt of statements) {
      if (stmt.trim()) {
        await conn.query(stmt);
      }
    }
    console.log('Schema created');
    
    // Update password
    const bcrypt = require('bcryptjs');
    const hash = bcrypt.hashSync('admin123', 10);
    await conn.query(`UPDATE user SET password = '${hash}' WHERE username = 'admin'`);
    console.log('Password updated to admin123');
    
    // Import buildings from digital twin
    const data = JSON.parse(fs.readFileSync('d:/数字孪生智能校园/campus-delivery-twin/assets/models/all_buildings_database.json', 'utf8'));
    const buildings = data.buildings;
    console.log(`Found ${Object.keys(buildings).length} buildings to import`);
    
    // Get max id
    const [maxResult] = await conn.query("SELECT MAX(id) as maxId FROM building");
    let nextId = (maxResult[0].maxId || 1) + 1;
    
    // Batch insert
    const batchSize = 500;
    const buildingList = Object.values(buildings);
    let inserted = 0;
    
    for (let i = 0; i < buildingList.length; i += batchSize) {
      const batch = buildingList.slice(i, i + batchSize);
      const values = batch.map(b => {
        const pos = b.pos || [0, 0, 0];
        const dim = b.dimensions_m || [50, 50];
        const type = b.type.includes('住宅') ? 'residential' : 
                     b.type.includes('商业') ? 'commercial' : 'office';
        const color = b.type.includes('超甲') ? '#ef4444' :
                      b.type.includes('甲级') ? '#f59e0b' :
                      b.type.includes('住宅') ? '#14b8a6' : '#6366f1';
        return [
          nextId++,
          b.real_name || `Building_${i}`,
          null, null, // lat/lng
          pos[0] || 0, pos[1] || 0, pos[2] || 0,
          b.height_m || 50,
          type, color,
          0, 0, // warehouse, landmark
          (pos[0] || 0) - dim[0] / 2,
          (pos[1] || 0) - dim[1] / 2,
          0,
          (pos[0] || 0) + dim[0] / 2,
          (pos[1] || 0) + dim[1] / 2,
          b.height_m || 50,
          0 // deleted
        ];
      });
      
      const placeholders = values.map(() => '(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)').join(',');
      await conn.query(`INSERT INTO building (id, name, latitude, longitude, x, y, z, height, type, color, is_warehouse, is_landmark, bbox_min_x, bbox_min_y, bbox_min_z, bbox_max_x, bbox_max_y, bbox_max_z, deleted) VALUES ${placeholders}`, values.flat());
      
      inserted += batch.length;
      if (inserted % 1000 === 0) console.log(`Inserted ${inserted} buildings`);
    }
    
    console.log(`Done! Total buildings: ${inserted}`);
    
    // Verify
    const [count] = await conn.query("SELECT COUNT(*) as cnt FROM building");
    console.log(`Total in DB: ${count[0].cnt}`);
    
  } catch (e) {
    console.error('Error:', e.message);
  } finally {
    if (conn) await conn.end();
  }
}

init();
