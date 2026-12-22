import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { Card } from './components/ui';

function HomePlaceholder() {
  return (
    <div className="mx-auto max-w-2xl px-4 py-20">
      <Card className="text-center space-y-2">
        <h1 className="text-2xl font-bold tracking-tight">Blogs System</h1>
        <p className="text-sm text-ghost-muted">Ghost-inspired UI Design System ready (3.1).</p>
      </Card>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<HomePlaceholder />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
