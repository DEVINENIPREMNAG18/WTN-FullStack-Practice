import React, { useEffect } from 'react';

// Higher-Order Component (HOC) adding lifecycle logging
export function withLogger(WrappedComponent, componentName) {
  return function LoggedComponent(props) {
    useEffect(() => {
      console.log(`[HOC Logger] ${componentName} mounted`);
      return () => console.log(`[HOC Logger] ${componentName} unmounted`);
    }, []);

    return (
      <div style={{ borderLeft: '3px solid #2563eb', paddingLeft: '10px', marginBottom: '12px' }}>
        <small style={{ color: '#64748b' }}>Wrapped by withLogger({componentName})</small>
        <WrappedComponent {...props} />
      </div>
    );
  };
}
