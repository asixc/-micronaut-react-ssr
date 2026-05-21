import React, { useState } from 'react';

function Login({error}) {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [loading, setLoading] = useState(false);
    const [loginError, setLoginError] = useState(error || '');

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setLoginError('');

        try {
            const res = await fetch('/api/login', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({username, password})
            });

            if (!res.ok) {
                setLoginError('Invalid username or password');
                setLoading(false);
                return;
            }

            const data = await res.json();
            sessionStorage.setItem('token', data.token);
            sessionStorage.setItem('name', data.name);
            sessionStorage.setItem('username', data.username);
            window.location.href = `/dashboard?token=${data.token}`;
        } catch {
            setLoginError('Connection error');
            setLoading(false);
        }
    };

    return (
        <html>
        <head>
            <title>Login</title>
            <meta charSet="UTF-8"/>
            <style>{`
                body { font-family: system-ui, sans-serif; background: #f5f5f5; margin: 0; }
                .login-container { max-width: 360px; margin: 80px auto; background: white; padding: 32px; border-radius: 12px; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
                h1 { text-align: center; color: #333; font-size: 24px; margin: 0 0 24px; }
                label { display: block; margin-bottom: 6px; color: #555; font-size: 14px; font-weight: 500; }
                input { width: 100%; padding: 10px 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 15px; box-sizing: border-box; }
                input:focus { outline: none; border-color: #2563eb; box-shadow: 0 0 0 3px rgba(37,99,235,0.1); }
                .field { margin-bottom: 16px; }
                button { width: 100%; padding: 11px; background: #2563eb; color: white; border: none; border-radius: 8px; font-size: 15px; font-weight: 600; cursor: pointer; }
                button:hover { background: #1d4ed8; }
                button:disabled { opacity: 0.6; cursor: default; }
                .error { background: #fef2f2; color: #dc2626; padding: 10px; border-radius: 8px; font-size: 14px; text-align: center; margin-bottom: 16px; }
                .hint { text-align: center; color: #888; font-size: 13px; margin-top: 16px; }
            `}</style>
        </head>
        <body>
            <div className="login-container">
                <h1>Sign In</h1>
                {loginError && <div className="error">{loginError}</div>}
                <form onSubmit={handleSubmit}>
                    <div className="field">
                        <label htmlFor="username">Username</label>
                        <input id="username" type="text" value={username}
                               onChange={e => setUsername(e.target.value)} placeholder="admin or demo" required/>
                    </div>
                    <div className="field">
                        <label htmlFor="password">Password</label>
                        <input id="password" type="password" value={password}
                               onChange={e => setPassword(e.target.value)} placeholder="same as username" required/>
                    </div>
                    <button type="submit" disabled={loading}>
                        {loading ? 'Signing in...' : 'Sign In'}
                    </button>
                </form>
                <div className="hint">Try admin/admin or demo/demo</div>
            </div>
        </body>
        </html>
    );
}

export default Login;
