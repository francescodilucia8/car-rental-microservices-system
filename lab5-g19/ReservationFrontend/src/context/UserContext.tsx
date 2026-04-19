import { createContext, useContext, useEffect, useState } from "react";

interface User {
    id: string;
    name: string;
    roles: string[];
    csrf?: string;
}

const UserContext = createContext<{ user: User | null }>({ user: null });
export const useUser = () => useContext(UserContext);

export function UserProvider({ children }: { children: React.ReactNode }) {
    const [user, setUser] = useState<User | null>(null);

    useEffect(() => {
        fetch("/me", { credentials: "include" })
            .then(res => res.ok ? res.json() : null)
            .then(data => {
                if (data && !data.error) {
                    setUser({
                        id: data.userInfo?.claims?.sub,
                        name: data.name,
                        roles: data.roles
                            .filter((r: string) => r.startsWith("ROLE_"))
                            .map((r: string) => r.replace("ROLE_", "")),
                        csrf: data.csrf,
                    });
                }
            });
    }, []);

    return (
        <UserContext.Provider value={{ user }}>
            {children}
        </UserContext.Provider>
    );
}
