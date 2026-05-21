import React, { useEffect, useState } from 'react';

function Dashboard({name, username, time}) {
    const [currentTime, setCurrentTime] = useState(time || '');

    useEffect(() => {
        const fetchTime = async () => {
            try {
                const res = await fetch('/api/time');
                const data = await res.json();
                setCurrentTime(data.now);
            } catch {}
        };
        fetchTime();
        const interval = setInterval(fetchTime, 5000);
        return () => clearInterval(interval);
    }, []);

    const handleLogout = () => {
        sessionStorage.removeItem('token');
        sessionStorage.removeItem('name');
        sessionStorage.removeItem('username');
        window.location.href = '/login';
    };

    return (
        <html>
        <head>
            <title>Dashboard</title>
            <meta charSet="UTF-8"/>
            <style>{`
                body { font-family: system-ui, sans-serif; background: #f0f4f8; margin: 0; }
                .navbar { background: #1e293b; color: white; padding: 14px 24px; display: flex; justify-content: space-between; align-items: center; }
                .navbar h2 { margin: 0; font-size: 18px; }
                .navbar button { background: #ef4444; color: white; border: none; padding: 8px 18px; border-radius: 6px; cursor: pointer; font-size: 14px; font-weight: 500; }
                .navbar button:hover { background: #dc2626; }
                .card { max-width: 640px; margin: 40px auto; background: white; border-radius: 12px; box-shadow: 0 2px 12px rgba(0,0,0,0.06); overflow: hidden; }
                .card-header { padding: 20px 24px; border-bottom: 1px solid #e5e7eb; }
                .card-header h1 { margin: 0; font-size: 22px; color: #111; }
                .card-header p { margin: 4px 0 0; color: #6b7280; font-size: 14px; }
                .card-body { padding: 24px; }
                .stat { display: flex; justify-content: space-between; padding: 12px 0; border-bottom: 1px solid #f3f4f6; }
                .stat:last-child { border-bottom: none; }
                .stat-label { color: #6b7280; font-size: 14px; }
                .stat-value { color: #111; font-size: 14px; font-weight: 600; }
                .home-link { display: block; text-align: center; margin-top: 24px; color: #2563eb; text-decoration: none; font-size: 14px; }
            `}</style>
        </head>
        <body>
            <nav className="navbar">
                <h2>React SSR App</h2>
                <button onClick={handleLogout}>Sign Out</button>
            </nav>
            <div className="card">
                <div className="card-header">
                    <h1>Welcome, {name}!</h1>
                    <p>You are signed in as @{username}</p>
                </div>
                <div className="card-body">
                    <div className="stat">
                        <span className="stat-label">Username</span>
                        <span className="stat-value">{username}</span>
                    </div>
                    <div className="stat">
                        <span className="stat-label">Role</span>
                        <span className="stat-value">User</span>
                    </div>
                    <div className="stat">
                        <span className="stat-label">Current Time</span>
                        <span className="stat-value">{currentTime}</span>
                    </div>
                    <div className="stat">
                        <span className="stat-label">Server Time (SSR)</span>
                        <span className="stat-value">{time}</span>
                    </div>
                </div>
            </div>
            <a className="home-link" href="/">Back to Home</a>
        </body>
        </html>
    );
}

export default Dashboard;
