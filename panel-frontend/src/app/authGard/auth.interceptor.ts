import { HttpEvent, HttpHandler, HttpHandlerFn, HttpInterceptor, HttpInterceptorFn, HttpRequest } from "@angular/common/http";
import { Injectable } from "@angular/core";
import { Observable } from "rxjs";


@Injectable()
export class AuthInterceptor implements HttpInterceptor {
    intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {

        const token = localStorage.getItem('gitlabToken');
        if (token) {
            req = req.clone({
                setHeaders: {
                    Authorization: `Bearer ${token}`
                }
            });
        } 
        return next.handle(req);
    }
}

export const authenticationInterceptor: HttpInterceptorFn = (req: HttpRequest<unknown>, next:
    HttpHandlerFn) => {
        let modifiedReq = req;
        const gitlabUrl = 'https://gitlab.univ-nantes.fr/api/v4';

        if(localStorage.getItem('jwtToken')){
            if(!req.url.startsWith(gitlabUrl)){
                const userToken = localStorage.getItem('jwtToken'); 
                modifiedReq = req.clone({
                    setHeaders: {
                        Authorization: `Bearer ${userToken}`
                    }
                });
                return next(modifiedReq);
            }else{
                return next(modifiedReq);
            }
        };
        return next(req);
    };